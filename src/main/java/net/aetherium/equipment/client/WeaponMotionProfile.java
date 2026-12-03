package net.aetherium.equipment.client;

public enum WeaponMotionProfile {
    SHURIKEN(0.015f,-0.035f,-0.12f,0.34f,-0.52f,0.82f,1.00f),
    SWORD(0.035f,-0.015f,-0.08f,0.52f,-0.92f,0.18f,0.24f),
    DAGGER(0.018f,-0.005f,-0.035f,0.26f,-0.48f,0.30f,0.12f),
    SPEAR(0.00f,-0.02f,-0.16f,0.16f,-0.18f,0.10f,0.78f),
    NAGINATA(0.025f,-0.025f,-0.10f,0.48f,-0.68f,0.28f,0.62f),
    SCYTHE(0.035f,-0.04f,-0.14f,0.58f,-0.88f,0.38f,0.50f),
    HAMMER(0.025f,-0.07f,-0.08f,0.66f,-0.22f,0.72f,0.18f),
    BOW(0.00f,-0.025f,-0.05f,0.24f,-0.08f,0.16f,0.10f),
    STAFF(0.025f,-0.02f,-0.10f,0.42f,-0.52f,0.36f,0.30f),
    FAN(0.02f,-0.015f,-0.035f,0.32f,-0.48f,0.44f,0.16f),
    SHIELD(0.00f,0.025f,-0.04f,0.18f,-0.12f,0.06f,0.12f),
    TALISMAN(0.00f,-0.01f,-0.025f,0.22f,-0.34f,0.22f,0.08f);

    public final float x,y,z,pitch,yaw,roll,reach;
    WeaponMotionProfile(float x,float y,float z,float pitch,float yaw,float roll,float reach) {
        this.x=x; this.y=y; this.z=z; this.pitch=pitch; this.yaw=yaw; this.roll=roll; this.reach=reach;
    }
}
