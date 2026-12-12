package dev.donutlooks.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import dev.donutlooks.Config;

/** Draws iron chestplates with the elytra icon. The real item is not changed. */
@Mixin(ItemModelResolver.class)
public class ItemLookMixin {
    @ModifyVariable(method = "appendItemLayers", at = @At("HEAD"), argsOnly = true)
    private ItemStack donutlooks$ironElytra(ItemStack stack) {
        if (!Config.get().ironElytra || !stack.is(Items.IRON_CHESTPLATE)) return stack;
        ItemStack copy = stack.copy();
        copy.set(DataComponents.ITEM_MODEL, BuiltInRegistries.ITEM.getKey(Items.ELYTRA));
        return copy;
    }
}
