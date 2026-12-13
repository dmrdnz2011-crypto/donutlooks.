package dev.donutlooks.mixin;

import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;

import dev.donutlooks.Config;
import dev.donutlooks.Presets;

/** Recolours the sky, horizon fog and clouds in the overworld. */
@Mixin(targets = "net.minecraft.world.attribute.EnvironmentAttributeProbe")
public class SkyColorMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private <V> void donutlooks$recolour(EnvironmentAttribute<V> attribute, float partialTicks,
            CallbackInfoReturnable<V> cir) {
        Object key = attribute;
        boolean isSky = key == EnvironmentAttributes.SKY_COLOR;
        boolean isFog = key == EnvironmentAttributes.FOG_COLOR;
        boolean isCloud = key == EnvironmentAttributes.CLOUD_COLOR;
        if (!isSky && !isFog && !isCloud) return;

        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.level.dimension() != Level.OVERWORLD) return;

        Config c = Config.get();
        Presets.Sky preset = Presets.parse(Presets.Sky.class, c.sky);
        if (preset == Presets.Sky.VANILLA) return;

        boolean custom = preset == Presets.Sky.CUSTOM;
        int colour = isSky
                ? (custom ? hex(c.customSky, 0x7B3FE4) : preset.sky)
                : (custom ? hex(c.customFog, 0xF4A6D7) : preset.fog);

        float r = ((colour >> 16) & 0xFF) / 255.0f;
        float g = ((colour >> 8) & 0xFF) / 255.0f;
        float blue = (colour & 0xFF) / 255.0f;
        // Sky and fog are three numbers, clouds have a fourth one for opacity.
        Object old = cir.getReturnValue();
        if (old instanceof Vector4fc v) {
            cir.setReturnValue((V) new Vector4f(r, g, blue, v.w()));
        } else if (old instanceof Vector3fc) {
            cir.setReturnValue((V) new Vector3f(r, g, blue));
        }
    }

    private static int hex(String text, int fallback) {
        try {
            return Integer.parseInt(text.replace("#", "").trim(), 16);
        } catch (NumberFormatException | NullPointerException e) {
            return fallback;
        }
    }
}
