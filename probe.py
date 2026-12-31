import subprocess, zipfile, glob, os
cp = open('cp.txt').read()
C = 'net.minecraft.client.'
classes = [C+x for x in 'gl.SamplerCache gui.ScreenRect gui.render.state.GuiElementRenderState'.split()]
out = ''
for c in classes:
    r = subprocess.run(['javap','-p','-cp',cp,c], capture_output=True, text=True)
    out += f'\n=== {c}\n' + (r.stdout + r.stderr).replace('net.minecraft.','m.').replace('public ','')
r = subprocess.run(['javap','-p','-c','-cp',cp,C+'render.GameRenderer'], capture_output=True, text=True).stdout
lines = r.splitlines()
for i,l in enumerate(lines):
    if ' render(net.minecraft.client.render.RenderTickCounter, boolean)' in l:
        j = i+1
        body = []
        while j < len(lines) and lines[j].strip():
            if 'invoke' in lines[j]: body.append(lines[j].strip())
            j += 1
        out += '\n=== GameRenderer.render calls\n' + '\n'.join(body)
open('result.txt','w').write(out)
for jar in cp.split(':'):
    if 'minecraft' in os.path.basename(jar).lower() and jar.endswith('.jar'):
        z = zipfile.ZipFile(jar)
        names = [n for n in z.namelist() if n.startswith('assets/minecraft/shaders/') and ('position_tex_color' in n or 'core/gui' in n or 'include/' in n)]
        if names:
            with open('shaders.txt','w') as f:
                for n in names: f.write(f'\n=== {n}\n' + z.read(n).decode())
