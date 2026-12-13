package dev.donutlooks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import dev.donutlooks.Config;
import dev.donutlooks.DonutLooks;
import dev.donutlooks.Presets;

/** First-person only. Changes what you see, never the real item. */
@Mixin(ItemModelResolver.class)
public class SwordLookMixin {
    @ModifyVariable(method = "appendItemLayers", at = @At("HEAD"), argsOnly = true)
    private ItemStack donutlooks$swapSword(ItemStack stack, ItemStackRenderState state, ItemStack original,
            ItemDisplayContext context, Level level, ItemOwner owner, int seed) {
        Presets.Sword style = Presets.parse(Presets.Sword.class, Config.get().sword);
        if (!context.firstPerson() || style.id == null || stack.isEmpty()) return stack;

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
}
