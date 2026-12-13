package dev.donutlooks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

/** Particle trail and wings, spawned on your own screen only. */
public final class Effects {
    private Effects() {
    }

    public enum Look {
        OFF("Off"), SPARKLE("Sparkle"), HEARTS("Hearts"), FLAME("Flame"), SOUL("Soul fire"), CHERRY("Cherry");

        public final String label;

        Look(String label) {
            this.label = label;
        }

        SimpleParticleType particle() {
            return switch (this) {
                case OFF -> null;
                case SPARKLE -> ParticleTypes.END_ROD;
                case HEARTS -> ParticleTypes.HEART;
                case FLAME -> ParticleTypes.FLAME;
                case SOUL -> ParticleTypes.SOUL_FIRE_FLAME;
                case CHERRY -> ParticleTypes.CHERRY_LEAVES;
            };
        }
    }

    public static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        ClientLevel level = client.level;
        if (player == null || level == null || client.isPaused() || player.isInvisible()) return;
        double yaw = Math.toRadians(player.getYRot());
        double backX = Math.sin(yaw);
        double backZ = -Math.cos(yaw);

        SimpleParticleType trail = Presets.parse(Look.class, Config.get().trail).particle();
        boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.001;
        if (trail != null && moving && player.tickCount % 2 == 0) {
            level.addParticle(trail, player.getX() + backX * 0.4, player.getY() + 0.15, player.getZ() + backZ * 0.4, 0, 0, 0);
        }

        SimpleParticleType wings = Presets.parse(Look.class, Config.get().wings).particle();
        // Hidden in first person so they never block your view.
        if (wings != null && !client.options.getCameraType().isFirstPerson() && player.tickCount % 4 == 0) {
            double sideX = Math.cos(yaw);
            double sideZ = Math.sin(yaw);
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 1; i <= 6; i++) {
                    double out = side * i * 0.16;
                    double up = 1.15 + Math.sin(i / 6.0 * Math.PI) * 0.45;
                    for (double drop = 0; drop <= 0.3; drop += 0.3) {
                        level.addParticle(wings, player.getX() + backX * 0.35 + sideX * out,
                                player.getY() + up - drop, player.getZ() + backZ * 0.35 + sideZ * out, 0, 0, 0);
                    }
                }
            }
        }
    }
}
