import json
import urllib.request
import urllib.error
import os

models = ["1180", "1181", "1182", "1183", "1184", "1185", "1186", "3180"]
base_url = "https://raw.githubusercontent.com/smartHomeHub/SmartIR/master/codes/climate/{}.json"

methods_code = ""
init_calls = ""

for model in models:
    url = base_url.format(model)
    try:
        req = urllib.request.Request(url)
        with urllib.request.urlopen(req) as response:
            data = json.loads(response.read().decode())
            commands = data.get("commands", {})
            
            method_body = f"    private static void init_{model}() {{\n"
            count = 0
            
            for mode, mode_data in commands.items():
                if mode == "off":
                    key = f"{model}_off_0"
                    method_body += f'        CODES.put("{key}", "{mode_data}");\n'
                    count += 1
                else:
                    if isinstance(mode_data, dict) and "auto" in mode_data:
                        for temp, b64 in mode_data["auto"].items():
                            key = f"{model}_{mode}_{temp}"
                            method_body += f'        CODES.put("{key}", "{b64}");\n'
                            count += 1
                            if count >= 100:
                                method_body += "    }\n\n"
                                methods_code += method_body
                                init_calls += f"        init_{model}();\n"
                                # We won't hit 100 per model for Gree typically, but just in case
            
            if count > 0 and not method_body.endswith("}\n\n"):
                method_body += "    }\n\n"
                methods_code += method_body
                init_calls += f"        init_{model}();\n"
            
        print(f"Downloaded and parsed {model}.json")
    except urllib.error.HTTPError as e:
        print(f"Skipping {model}.json (HTTP {e.code})")
    except Exception as e:
        print(f"Error parsing {model}.json: {e}")

java_code = f"""package com.example.simpleac;

import java.util.HashMap;
import java.util.Map;
import android.util.Base64;

public class GreeIrCodes {{
    private static final Map<String, String> CODES = new HashMap<>();

    static {{
{init_calls}
    }}

{methods_code}
    public static int[] getCode(String model, String mode, int temp) {{
        String key = model + "_" + mode.toLowerCase() + "_" + temp;
        if (!CODES.containsKey(key)) {{
            if ("off".equals(mode)) key = model + "_off_0";
            else key = model + "_cool_22";
        }}
        
        String b64 = CODES.get(key);
        if (b64 == null) return null;
        return decodeBroadlink(b64);
    }}

    private static int[] decodeBroadlink(String b64) {{
        byte[] data = Base64.decode(b64, Base64.DEFAULT);
        if (data == null || data.length < 4 || data[0] != 0x26) return new int[0];
        
        int length = (data[2] & 0xFF) | ((data[3] & 0xFF) << 8);
        int[] payload = new int[length];
        for (int i = 0; i < length && (i + 4) < data.length; i++) {{
            payload[i] = data[i + 4] & 0xFF;
        }}
        
        int timingCount = 0;
        for (int i = 0; i < payload.length; ) {{
            if (payload[i] == 0) {{
                if (i + 2 < payload.length) {{
                    timingCount++;
                    i += 3;
                }} else break;
            }} else {{
                timingCount++;
                i++;
            }}
        }}
        
        int[] timings = new int[timingCount];
        int tIdx = 0;
        for (int i = 0; i < payload.length; ) {{
            int val = payload[i];
            if (val == 0) {{
                if (i + 2 < payload.length) {{
                    int val2 = ((payload[i+1] & 0xFF) << 8) | (payload[i+2] & 0xFF);
                    timings[tIdx++] = (int) Math.round(val2 * 32.84);
                    i += 3;
                }} else break;
            }} else {{
                timings[tIdx++] = (int) Math.round(val * 32.84);
                i++;
            }}
        }}
        return timings;
    }}
}}
"""

with open("app/src/main/java/com/example/simpleac/GreeIrCodes.java", "w") as f:
    f.write(java_code)

print("GreeIrCodes.java generated with base64 strings.")
