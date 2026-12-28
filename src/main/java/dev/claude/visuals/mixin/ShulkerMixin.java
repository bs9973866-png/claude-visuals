package dev.claude.visuals.mixin;

import dev.claude.visuals.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public class ShulkerMixin {
    @Shadow
    protected Slot focusedSlot;

    @Inject(method = "render", at = @At("TAIL"))
    private void claudevisuals$preview(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!Modules.SHULKER.enabled || focusedSlot == null) return;
        ItemStack box = focusedSlot.getStack();
        if (!(box.getItem() instanceof BlockItem item) || !(item.getBlock() instanceof ShulkerBoxBlock)) return;
        ContainerComponent content = box.get(DataComponentTypes.CONTAINER);
        if (content == null) return;
        DefaultedList<ItemStack> stacks = DefaultedList.ofSize(27, ItemStack.EMPTY);
        content.copyTo(stacks);
        int x = 4, y = 4;
        context.fill(x, y, x + 9 * 18 + 6, y + 3 * 18 + 6, 0xF01A1918);
        for (int i = 0; i < 27; i++) {
            int sx = x + 4 + i % 9 * 18, sy = y + 4 + i / 9 * 18;
            context.drawItem(stacks.get(i), sx, sy);
            context.drawStackOverlay(MinecraftClient.getInstance().textRenderer, stacks.get(i), sx, sy);
        }
    }
}
