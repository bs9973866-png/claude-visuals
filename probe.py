import subprocess, sys
cp = open('cp.txt').read()
groups = {
 'held': ['net.minecraft.client.render.item.HeldItemRenderer'],
 'game': ['net.minecraft.client.render.GameRenderer','net.minecraft.client.render.Camera'],
 'layers': ['net.minecraft.client.render.RenderLayers','net.minecraft.client.render.VertexConsumer'],
 'fabric': ['net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents','net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext','net.fabricmc.fabric.api.client.rendering.v1.world.WorldTerrainRenderContext','net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents$AfterEntities'],
 'misc': ['net.minecraft.client.util.math.MatrixStack','net.minecraft.client.render.state.CameraRenderState','net.minecraft.client.render.state.WorldRenderState'],
}
for name, classes in groups.items():
    out = subprocess.run(['javap','-p','-cp',cp]+classes, capture_output=True, text=True)
    lines = [l.strip().replace('net.minecraft.','m.').replace('public ','') for l in (out.stdout+out.stderr).splitlines()
             if ('(' in l or 'class' in l or 'interface' in l or 'error' in l)]
    if name in ('game','held'):
        lines = [l for l in lines if any(w in l for w in ('class','renderFirstPersonItem','swing','Swing','Equip','renderItem','getFov','Offset','getCameraPos','getPos','getYaw','getPitch','getRotation','renderHand','Camera'))]
    text = '\n'.join(lines)
    for i in range(0, min(len(text), 36000), 3600):
        print(f'::notice title={name}{i//3600:02d}::' + text[i:i+3600].replace('%','%25').replace('\n','%0A'))
