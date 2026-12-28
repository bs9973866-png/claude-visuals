import subprocess, re
cp = open('cp.txt').read()
m='net.minecraft.'
groups = {
 'a': [('client.option.KeyBinding', r'setPressed|isPressed|class'), ('client.option.GameOptions', r'sprintKey|sneakKey|SprintToggled|SneakToggled'), ('entity.player.ItemCooldownManager', r'getCooldownProgress|isCoolingDown'), ('entity.player.PlayerEntity', r'getAttackCooldownProgress|getItemCooldownManager|getInventory|canSee'), ('client.network.ClientPlayNetworkHandler', r'onEntityStatus|onWorldTimeUpdate|sendChatCommand|sendChatMessage|onGameMessage|onPlayerList|getServerInfo'), ('network.packet.s2c.play.EntityStatusS2CPacket', r'get'), ('client.network.ServerInfo', r'address|String name')],
 'b': [('client.gui.hud.ChatHud', r'addMessage|messages|visibleMessages|void refresh|reset\('), ('client.gui.hud.ChatHudLine', r'.'), ('client.gui.screen.ingame.HandledScreen', r'focusedSlot|drawMouseoverTooltip|void render\('), ('component.type.ContainerComponent', r'public|stream|copyTo'), ('entity.TntEntity', r'getFuse'), ('client.network.ClientPlayerInteractionManager', r'attackEntity')],
 'c': [('client.render.Camera', r'update\(|setRotation|setPos'), ('entity.Entity', r'changeLookDirection|getYaw\(|getPitch\('), ('client.Mouse', r'onMouseScroll|updateMouse'), ('client.option.Perspective', r'.'), ('client.gui.screen.multiplayer.ConnectScreen', r'connect\('), ('client.network.ServerAddress', r'parse'), ('client.gui.screen.DisconnectedScreen', r'class|DisconnectedScreen\('), ('client.font.TextVisitFactory', r'visit'), ('client.sound.PositionedSoundInstance', r'master|ui\('), ('sound.SoundEvent', r' of\(')],
 'd': [('client.render.entity.EntityRenderer', r'hasLabel|renderLabel'), ('client.render.entity.LivingEntityRenderer', r'hasLabel'), ('client.render.entity.PlayerEntityRenderer', r'hasLabel|renderLabel'), ('client.world.ClientWorld', r'getEntities|getPlayers|disconnect'), ('client.MinecraftClient', r'getCurrentServerEntry|isInSingleplayer|void disconnect|getServer\('), ('entity.effect.StatusEffectInstance', r'getDuration|getEffectType|isInfinite')],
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
