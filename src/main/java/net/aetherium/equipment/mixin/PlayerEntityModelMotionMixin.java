package net.aetherium.equipment.mixin;

import net.aetherium.equipment.EquipmentMetadata;
import net.aetherium.equipment.client.WeaponMotionEngine;
import net.aetherium.equipment.client.WeaponMotionProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

/** Adds weapon-family-specific arm and torso accents to the third-person player pose. */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMotionMixin {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart body;

    private static final Map<Integer, Boolean> AETHERIUM$SHURIKEN_RELEASED = new HashMap<>();
    private static final Map<Integer, Float> AETHERIUM$LAST_SWING_PROGRESS = new HashMap<>();
    private static final Map<Integer, Integer> AETHERIUM$LAST_SWING_TICK = new HashMap<>();
    private static final Map<Integer, Integer> AETHERIUM$COMBO_BEAT = new HashMap<>();

    @Inject(method="setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V", at=@At("TAIL"))
    private void aetherium$poseWeapon(PlayerEntityRenderState state, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        if (state.handSwingProgress <= 0.02f) {
            float previous = AETHERIUM$LAST_SWING_PROGRESS.getOrDefault(state.id, 0.0f);
            if (previous > 0.60f) {
                int lastTick = AETHERIUM$LAST_SWING_TICK.getOrDefault(state.id, -1000);
                int beat = (int) client.world.getTime() - lastTick <= 12
                        ? (AETHERIUM$COMBO_BEAT.getOrDefault(state.id, -1) + 1) % 3 : 0;
                AETHERIUM$COMBO_BEAT.put(state.id, beat);
                AETHERIUM$LAST_SWING_TICK.put(state.id, playerTick(client, state.id));
            }
            AETHERIUM$SHURIKEN_RELEASED.remove(state.id);
            AETHERIUM$LAST_SWING_PROGRESS.remove(state.id);
            return;
        }
        if (!state.handSwinging) return;

        if (!(client.world.getEntityById(state.id) instanceof PlayerEntity player)) return;
        Arm arm = player.getMainArm();
        var held = player.getMainHandStack();
        var resolved = EquipmentMetadata.resolve(held,
                net.aetherium.equipment.AetheriumEquipmentClient.getCatalog());
        if (resolved.isEmpty()) return;
        var profile = WeaponMotionEngine.profile(resolved.get());
        if (profile.isEmpty()) return;

        WeaponMotionProfile p = profile.get();
        float progress = state.handSwingProgress;
        float previous = AETHERIUM$LAST_SWING_PROGRESS.getOrDefault(state.id, 0.0f);

        AETHERIUM$LAST_SWING_PROGRESS.put(state.id, progress);
        int comboBeat = AETHERIUM$COMBO_BEAT.getOrDefault(state.id, 0);
        WeaponComboSequence combo = WeaponComboSequence.forSwing(p, comboBeat);
        float envelope = (float) Math.sin(Math.PI * Math.min(1.0f, progress));
        float snap = envelope * envelope * (1.0f + comboBeat * 0.08f);
        ModelPart striking = arm == Arm.RIGHT ? rightArm : leftArm;
        ModelPart balancing = arm == Arm.RIGHT ? leftArm : rightArm;
        float side = arm == Arm.RIGHT ? 1.0f : -1.0f;

        striking.pitch += p.pitch * envelope * 0.55f;
        striking.yaw += p.yaw * side * envelope * 0.42f;
        striking.roll += p.roll * side * envelope * 0.55f;
        body.yaw += p.yaw * side * snap * 0.10f;

        if (p == WeaponMotionProfile.SHURIKEN) {
            striking.roll += side * 0.22f * snap;
            balancing.roll -= side * 0.10f * envelope;
            if (progress >= combo.strike() && !AETHERIUM$SHURIKEN_RELEASED.getOrDefault(state.id, false)) {
                AETHERIUM$SHURIKEN_RELEASED.put(state.id, true);
                WeaponMotionEngine.spawnShurikenVisual(player, held);
            }
        } else if (p == WeaponMotionProfile.SWORD || p == WeaponMotionProfile.NAGINATA
                || p == WeaponMotionProfile.SCYTHE) {
            balancing.pitch -= 0.12f * envelope;
            striking.yaw += side * 0.12f * snap;
        } else if (p == WeaponMotionProfile.HAMMER) {
            striking.pitch -= 0.18f * snap;
            body.pitch -= 0.035f * snap;
        } else if (p == WeaponMotionProfile.SPEAR || p == WeaponMotionProfile.DAGGER) {
            striking.pitch -= 0.14f * snap;
            body.pitch -= 0.025f * snap;
        }
    }
}
