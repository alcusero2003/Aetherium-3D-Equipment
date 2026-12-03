package net.aetherium.equipment.client;

import net.aetherium.equipment.EquipmentCatalog;
import net.aetherium.equipment.EquipmentMetadata;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;
import java.util.Locale;
import java.util.Optional;

/** Cosmetic first-person motion only. Paper remains authoritative for combat. */
public final class WeaponMotionEngine {
    private WeaponMotionEngine() {}

    public static Optional<WeaponMotionProfile> profile(EquipmentMetadata.Resolved item) {
        if (item == null || item.entry() == null) return Optional.empty();
        EquipmentCatalog.Entry entry=item.entry();
        String key=(entry.id()+" "+entry.category()+" "+entry.title()).toLowerCase(Locale.ROOT);
        if (key.contains("shuriken") || key.contains("throwing_star") || key.contains("bo-shuriken")) return Optional.of(WeaponMotionProfile.SHURIKEN);
        if (key.contains("naginata")) return Optional.of(WeaponMotionProfile.NAGINATA);
        if (key.contains("scythe") || key.contains("guada")) return Optional.of(WeaponMotionProfile.SCYTHE);
        if (key.contains("spear") || key.contains("lanza") || key.contains("javelin")) return Optional.of(WeaponMotionProfile.SPEAR);
        if (key.contains("dagger") || key.contains("daga") || key.contains("kunai")) return Optional.of(WeaponMotionProfile.DAGGER);
        if (key.contains("hammer") || key.contains("martillo") || key.contains("maul")) return Optional.of(WeaponMotionProfile.HAMMER);
        if (key.contains("bow") || key.contains("arco") || key.contains("crossbow")) return Optional.of(WeaponMotionProfile.BOW);
        if (key.contains("staff") || key.contains("bast")) return Optional.of(WeaponMotionProfile.STAFF);
        if (key.contains("fan") || key.contains("abanico")) return Optional.of(WeaponMotionProfile.FAN);
        if (key.contains("shield") || key.contains("escudo")) return Optional.of(WeaponMotionProfile.SHIELD);
        if (key.contains("talisman") || key.contains("talism")) return Optional.of(WeaponMotionProfile.TALISMAN);
        if (key.contains("sword") || key.contains("katana") || key.contains("espada") || key.contains("blade")) return Optional.of(WeaponMotionProfile.SWORD);
        return Optional.empty();
    }

    public static void animateFirstPerson(MatrixStack matrices, EquipmentMetadata.Resolved item,float swingProgress,Arm arm) {
        if (swingProgress<=0.001f) return;
        Optional<WeaponMotionProfile> selected=profile(item);
        if (selected.isEmpty()) return;
        WeaponMotionProfile p=selected.get();
        float phase=(float)Math.sin(Math.PI*Math.min(1.0f,swingProgress));
        float snap=phase*phase;
        float side=arm==Arm.RIGHT?1.0f:-1.0f;
        matrices.translate(p.x*side*phase,p.y*phase+(p==WeaponMotionProfile.SHURIKEN?0.012f*snap:0.0f),p.z*phase-p.reach*snap*0.045f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(p.pitch*phase));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(p.yaw*side*phase));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(p.roll*side*phase));
        if (p==WeaponMotionProfile.SHURIKEN) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation((float)Math.toRadians(42.0f)*snap*side));
        } else if (p==WeaponMotionProfile.SWORD || p==WeaponMotionProfile.NAGINATA || p==WeaponMotionProfile.SCYTHE) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float)Math.toRadians(18.0f)*snap*side));
        } else if (p==WeaponMotionProfile.HAMMER) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotation((float)Math.toRadians(-16.0f)*snap));
        }
    }
}
