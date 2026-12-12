package dev.donutlooks.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import dev.donutlooks.Config;
import dev.donutlooks.DonutLooks;
import dev.donutlooks.Presets;

/** First-person only. Changes what you see, never the real item. */
@Mixin(ItemInHandRenderer.class)
public class HeldItemMixin {
    @ModifyVariable(method = "renderItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack donutlooks$swapSword(ItemStack stack) {
        Presets.Sword style = Presets.parse(Presets.Sword.class, Config.get().sword);
        if (style.id == null || stack.isEmpty()) return stack;

        Identifier item = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!item.getNamespace().equals("minecraft") || !item.getPath().endsWith("_sword")) return stack;
        // Leave special swords that the server already gives a custom model.
        Identifier model = stack.get(DataComponents.ITEM_MODEL);
        if (model != null && !model.equals(item)) return stack;

        String tier = item.getPath().substring(0, item.getPath().length() - "_sword".length());
        ItemStack copy = stack.copy();
        copy.set(DataComponents.ITEM_MODEL,
                Identifier.fromNamespaceAndPath(DonutLooks.ID, style.id + "_" + tier));
        return copy;
    }

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void donutlooks$before(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
            PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        Config c = Config.get();
        Presets.Hand hand = Presets.parse(Presets.Hand.class, c.hand);
        boolean custom = hand == Presets.Hand.CUSTOM;
        float scale = custom ? c.scale : hand.scale;

        pose.pushPose();
        pose.translate(custom ? c.x : hand.x, custom ? c.y : hand.y, 0.0f);
        pose.scale(scale, scale, scale);
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void donutlooks$after(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
            PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
