package net.aetherium.equipment.client;

import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Client-only 3D visual projectile rendered by the vanilla item-entity renderer. */
public final class ShurikenVisualProjectile extends ItemEntity {
    private int visualLifetime;

    public ShurikenVisualProjectile(World world, double x, double y, double z, ItemStack stack) {
        super(world, x, y, z, stack.copyWithCount(1));
        setNoGravity(true);
        setPickupDelay(32767);
        setVelocity(0.0, 0.0, 0.0);
    }

    @Override
    public void tick() {
        if (!getWorld().isClient()) {
            discard();
            return;
        }
        visualLifetime++;
        if (visualLifetime > 28) {
            discard();
            return;
        }
        super.tick();
        setNoGravity(true);
        setPickupDelay(32767);
        setYaw(getYaw() + 42.0f);
        setPitch(getPitch() + 18.0f);
    }
}
