import os
from PIL import Image

try:
    for f in os.listdir("/images/"):
        if f.endswith(".webp"):
            old_path = os.path.join("/images/", f)
            new_path = os.path.join("/images/", f.replace(".webp", ".jpg"))
            print(f"Converting {old_path} to {new_path}...")
            Image.open(old_path).convert("RGB").save(new_path, "jpeg")
    print("Done converting!")
except Exception as e:
    print(e)
