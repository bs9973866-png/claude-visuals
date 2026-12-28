import base64, glob, subprocess, sys
from PIL import Image
files = sorted(glob.glob('**/screenshots/*.png', recursive=True))
print(files)
name = sys.argv[1]
match = [f for f in files if f.endswith(name + '.png')]
if match:
    img = Image.open(match[0]).convert('RGB')
    img.thumbnail((854, 480))
    for q in (80, 65, 50, 40, 30, 20, 14, 9):
        img.save('s.jpg', quality=q)
        data = base64.b64encode(open('s.jpg', 'rb').read()).decode()
        if len(data) <= 35000: break
    for i in range(0, len(data), 3600):
        print('::notice title=%s%02d::%s' % (name, i // 3600, data[i:i + 3600]))
