import subprocess
cp = open('cp.txt').read()
for name, cls in [('sky','net.minecraft.client.render.SkyRendering'),('skystate','net.minecraft.client.render.state.SkyRenderState'),('fog','net.minecraft.client.render.fog.FogRenderer')]:
    out = subprocess.run(['javap','-p','-cp',cp,cls], capture_output=True, text=True)
    text = '\n'.join(l.strip().replace('net.minecraft.','m.').replace('public ','') for l in (out.stdout+out.stderr).splitlines())
    for i in range(0, min(len(text), 18000), 3600):
        print(f'::notice title={name}{chr(97+i//3600)}::' + text[i:i+3600].replace('%','%25').replace('\n','%0A'))
