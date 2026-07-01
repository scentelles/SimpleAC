import base64

def broadlink_to_microseconds(b64_string):
    data = base64.b64decode(b64_string)
    
    # Check it's an IR packet
    if data[0] != 0x26:
        raise ValueError("Not a Broadlink IR packet")
        
    repeats = data[1]
    length = data[2] | (data[3] << 8)
    
    payload = data[4:4+length]
    
    timings = []
    i = 0
    while i < len(payload):
        val = payload[i]
        if val == 0:
            if i + 2 < len(payload):
                val2 = (payload[i+1] << 8) | payload[i+2]
                timings.append(round(val2 * 32.84))
                i += 3
            else:
                break
        else:
            timings.append(round(val * 32.84))
            i += 1
            
    return timings

off_b64 = "JgAkAQABJpQVExUSFTcUExUTFhEVExUTFRIVNxU2FTcVExQTFRMVEhUTFRIVExUSFRMUNxUTFRIVExUSFBQVExQ3FRMVNhQUFhEVNxUTFQACjxYRFRMVEhUTFRMUExUTExQVExMUFRMUExUTFRIVExQTFRMUExQUFRIVExUTExQVExUSFRMVEhQ4FRIVExU3FDcVAAUfAAEllRUSFhIVNhUTFBQUExUTFRIVExU2FTcVNhUTFRMVEhUTFRIUFBUSFRMVEhQ4FRIVExUTFBMVExQTFTcUNxU3FRIVExU3FBMVAAKPFhIVExQTFRMUExUTFBMVExUSFRMVEhQUFRIUFBUSFRMUFBQTFRMVEhUTFRIVExQTFRMVEhUTFRIVExUSFTcVNxUADQUAAAAA"
on_b64 = "JgAkAQABJZUUNxUTFBMVNxUTFBMVExMUFBQUNxU3FBMVExUSFRMUExQUFRMUExUTExQWNhQTFRMTFBUTFBMUFBQ3FRMVNxQTFRMUNxQUFQACjxUTFRIVExQTFRMUExQUFRIVExUTExQVExMUFBQUExUTFBMWEhQTFBQVEhUTFBMVExUSFBQVEhUTFDgUExQUFDcVAAUfAAEllRY2FBMVExM4FBQVEhUTFRIVExQ4FDcVExUSFRMUExQUFBMVExUSFRMUFBQ3FRMUExUTFBMVExQTFTcWNhQ3FRMUExU3FRIVAAKQFRIVExUSFRMUExUTFRMUExUTExQVExQTFRMTFBYSFBMWEhQTFRMVEhQUFRIUFBYRFRMVExQTFBQUNxUTFBMVNxUADQUAAAAA"

off_timings = broadlink_to_microseconds(off_b64)
on_timings = broadlink_to_microseconds(on_b64)

print("OFF_TIMINGS:")
print(f"int[] offTimings = {{{', '.join(map(str, off_timings))}}};")
print("\nON_TIMINGS:")
print(f"int[] onTimings = {{{', '.join(map(str, on_timings))}}};")
