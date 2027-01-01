import subprocess, zipfile, glob, os
cp = open('cp.txt').read()
C = 'net.minecraft.client.'
classes = ['com.mojang.blaze3d.systems.CommandEncoder','com.mojang.blaze3d.systems.RenderPass','com.mojang.blaze3d.systems.GpuDevice',
 'com.mojang.blaze3d.pipeline.RenderPipeline$Builder','com.mojang.blaze3d.pipeline.BlendFunction',
 C+'render.RenderLayer', C+'render.RenderSetup', C+'render.RenderSetup$Builder']
out = ''
for c in classes:
    r = subprocess.run(['javap','-p','-cp',cp,c], capture_output=True, text=True)
    out += f'\n=== {c}\n' + (r.stdout + r.stderr).replace('net.minecraft.','m.').replace('public ','')
r = subprocess.run(['javap','-p','-cp',cp,C+'font.TextRenderer'], capture_output=True, text=True).stdout
out += '\n=== TextRenderer\n' + '\n'.join(l for l in r.splitlines() if ' draw' in l or 'prepare' in l or 'TextLayerType' in l).replace('net.minecraft.','m.')
open('result.txt','w').write(out)
