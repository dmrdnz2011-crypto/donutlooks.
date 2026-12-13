package dev.donutlooks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;

import dev.donutlooks.Config;
import dev.donutlooks.Presets;

/** Hand size and position, first person only. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HeldItemMixin {
    @Redirect(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void donutlooks$resize(ItemStackRenderState state, PoseStack pose, SubmitNodeCollector collector,
            int light, int overlay, int outline) {
        Config c = Config.get();
        Presets.Hand hand = Presets.parse(Presets.Hand.class, c.hand);
        boolean custom = hand == Presets.Hand.CUSTOM;
        float scale = custom ? c.scale : hand.scale;

        pose.pushPose();
        pose.translate(custom ? c.x : hand.x, custom ? c.y : hand.y, 0.0f);
        pose.scale(scale, scale, scale);
        state.submit(pose, collector, light, overlay, outline);
        pose.popPose();
    }
}
