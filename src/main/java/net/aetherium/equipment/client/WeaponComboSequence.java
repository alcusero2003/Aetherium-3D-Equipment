package net.aetherium.equipment.client;

/** Three-beat presentation rhythm used to vary consecutive swings by weapon family. */
public record WeaponComboSequence(int beat, float windup, float strike, float recovery) {
    public static WeaponComboSequence forSwing(WeaponMotionProfile profile, int beat) {
        int step = Math.floorMod(beat, 3);
        return switch (profile) {
            case SHURIKEN -> switch (step) {
                case 0 -> new WeaponComboSequence(0, 0.22f, 0.52f, 0.26f);
                case 1 -> new WeaponComboSequence(1, 0.14f, 0.40f, 0.18f);
                default -> new WeaponComboSequence(2, 0.30f, 0.62f, 0.34f);
            };
            case SWORD, NAGINATA, SCYTHE -> switch (step) {
                case 0 -> new WeaponComboSequence(0, 0.28f, 0.58f, 0.30f);
                case 1 -> new WeaponComboSequence(1, 0.18f, 0.46f, 0.22f);
                default -> new WeaponComboSequence(2, 0.34f, 0.68f, 0.38f);
            };
            case DAGGER -> new WeaponComboSequence(step, 0.10f + step * 0.035f,
                    0.34f + step * 0.06f, 0.14f + step * 0.025f);
            case SPEAR -> new WeaponComboSequence(step, 0.20f, 0.48f + step * 0.05f, 0.24f);
            case HAMMER -> new WeaponComboSequence(step, 0.34f, 0.66f, 0.40f);
            default -> new WeaponComboSequence(step, 0.20f, 0.50f, 0.24f);
        };
    }
}
