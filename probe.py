import subprocess, re
cp = open('cp.txt').read()
m='net.minecraft.'
groups = {
 'hud': [('client.gui.hud.InGameHud', r'render|class')],
 'overlay': [('client.gui.hud.InGameOverlayRenderer', r'render|class'), ('client.render.GameRenderer', r'tilt|Nausea|nausea|getFov|class'), ('client.render.OverlayTexture', r'.'), ('client.world.ClientWorld', r'setTime|tickTime|class'), ('client.world.ClientWorld$Properties', r'Time|class')],
 'item': [('client.render.entity.ItemEntityRenderer', r'.'), ('client.render.entity.state.ItemEntityRenderState', r'.'), ('client.render.entity.state.ItemStackEntityRenderState', r'.'), ('entity.ItemEntity', r'getRotation|class')],
 'menu': [('client.gui.screen.TitleScreen', r'TitleScreen\(|class'), ('client.gui.screen.world.SelectWorldScreen', r'SelectWorldScreen\('), ('client.gui.screen.multiplayer.MultiplayerScreen', r'MultiplayerScreen\('), ('client.gui.screen.option.OptionsScreen', r'OptionsScreen\('), ('client.option.GameOptions', r'getCloudRenderMode|getEntityShadows|getParticles|getBiomeBlend|getEntityDistance|getMipmap|getViewDistance|getSimulationDistance|getImprovedTransparency|getWeather|getCutout|getMenuBackground|getChunkFade|getVignette|getLeaves|getAo\b')],
 'score': [('scoreboard.Scoreboard', r'getScoreboardEntries|getObjectiveForSlot|getScoreHolderTeam|class'), ('scoreboard.ScoreboardEntry', r'.'), ('scoreboard.Team', r'decorateName'), ('scoreboard.ScoreboardObjective', r'getDisplayName'), ('entity.JumpingMount', r'.'), ('client.network.ClientPlayerEntity', r'getJumpingMount|class')],
}
for name, classes in groups.items():
    lines=[]
    for c, pat in classes:
        out = subprocess.run(['javap','-p','-cp',cp,m+c], capture_output=True, text=True)
        lines.append('== '+c)
        lines += [l.strip().replace('net.minecraft.','m.').replace('public ','') for l in (out.stdout+out.stderr).splitlines() if re.search(pat,l) and 'lambda' not in l and 'method_' not in l]
    text='\n'.join(lines)
    for i in range(0, min(len(text), 18000), 3600):
        print(f'::notice title={name}{chr(97+i//3600)}::' + text[i:i+3600].replace('%','%25').replace('\n','%0A'))
