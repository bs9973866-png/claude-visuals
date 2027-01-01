package dev.aurora.mixin;

import dev.aurora.module.Modules;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatHud.class)
public class ChatHudMixin {
    @Unique
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    @Unique
    private String aurora$last, aurora$shown;
    @Unique
    private int aurora$count;

    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;"
            + "Lnet/minecraft/client/gui/hud/MessageIndicator;)V", at = @At("HEAD"), argsOnly = true)
    private Text aurora$decorate(Text message) {
        if (!Modules.CHAT.enabled) return message;
        String raw = message.getString();
        ChatHudAccessor chat = (ChatHudAccessor) this;
        List<ChatHudLine> lines = chat.aurora$messages();
        boolean repeat = Modules.CHAT.stack() && raw.equals(aurora$last) && !lines.isEmpty()
                && lines.get(0).content().getString().equals(aurora$shown);
        aurora$count = repeat ? aurora$count + 1 : 1;
        aurora$last = raw;
        MutableText out = Text.empty();
        if (Modules.CHAT.time()) {
            out.append(Text.literal(LocalTime.now().format(TIME) + " ").formatted(Formatting.DARK_GRAY));
        }
        // A gold marker on lines where someone else wrote your name.
        String own = MinecraftClient.getInstance().getSession().getUsername();
        if (Modules.CHAT.mentions() && raw.indexOf(own, 1) > 1 && !raw.startsWith("<" + own)) {
            out.append(Text.literal("» ").formatted(Formatting.GOLD, Formatting.BOLD));
        }
        out.append(message);
        if (repeat) {
            lines.remove(0);
            chat.aurora$refresh();
            out.append(Text.literal(" x" + aurora$count).formatted(Formatting.GOLD));
        }
        aurora$shown = out.getString();
        return out;
    }
}
