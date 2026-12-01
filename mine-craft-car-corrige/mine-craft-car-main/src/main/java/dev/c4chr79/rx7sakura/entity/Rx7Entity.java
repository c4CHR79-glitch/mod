package dev.c4chr79.rx7sakura.entity;

import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Rideable RX-7 with synchronized lights, wipers, horn and hood state. */
public class Rx7Entity extends Entity {
    private static final TrackedData<Boolean> HEADLIGHTS = DataTracker.registerData(Rx7Entity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> WIPERS = DataTracker.registerData(Rx7Entity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> HOOD_OPEN = DataTracker.registerData(Rx7Entity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final double MAX_FORWARD_SPEED = 0.34;
    private static final double MAX_REVERSE_SPEED = 0.16;
    private static final double ACCELERATION = 0.012;
    private static final double COAST = 0.985;
    private static final double BRAKE = 0.90;
    private int wiperSoundCooldown;

    public Rx7Entity(EntityType<? extends Rx7Entity> type, World world) { super(type, world); }

    @Override protected void initDataTracker() {
        dataTracker.startTracking(HEADLIGHTS, false);
        dataTracker.startTracking(WIPERS, false);
        dataTracker.startTracking(HOOD_OPEN, false);
    }

    public double getSpeedKmh() { return Math.sqrt(getVelocity().x * getVelocity().x + getVelocity().z * getVelocity().z) * 72.0; }
    public boolean areHeadlightsOn() { return dataTracker.get(HEADLIGHTS); }
    public boolean areWipersOn() { return dataTracker.get(WIPERS); }
    public boolean isHoodOpen() { return dataTracker.get(HOOD_OPEN); }
    public boolean isEngineRunning() { return hasPassengers() || getSpeedKmh() > 1.0; }

    public void toggleWipers() {
        dataTracker.set(WIPERS, !areWipersOn());
        getWorld().playSound(null, getX(), getY(), getZ(), SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(),
                SoundCategory.NEUTRAL, 0.35f, 0.7f);
        wiperSoundCooldown = 8;
    }

    public void honk() {
        getWorld().playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_GOAT_AMBIENT.value(),
                SoundCategory.NEUTRAL, 1.4f, 1.0f);
    }

    public void toggleHood() {
        dataTracker.set(HOOD_OPEN, !isHoodOpen());
        getWorld().playSound(null, getX(), getY(), getZ(), SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN,
                SoundCategory.NEUTRAL, 0.7f, 1.3f);
    }

    @Override protected void readCustomDataFromNbt(NbtCompound nbt) {
        dataTracker.set(HEADLIGHTS, nbt.getBoolean("HeadlightsOn"));
        dataTracker.set(WIPERS, nbt.getBoolean("WipersOn"));
        dataTracker.set(HOOD_OPEN, nbt.getBoolean("HoodOpen"));
    }

    @Override protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("HeadlightsOn", areHeadlightsOn());
        nbt.putBoolean("WipersOn", areWipersOn());
        nbt.putBoolean("HoodOpen", isHoodOpen());
    }

    @Override public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (getWorld().isClient) return ActionResult.SUCCESS;
        if (player.isSneaking()) {
            boolean on = !areHeadlightsOn();
            dataTracker.set(HEADLIGHTS, on);
            player.sendMessage(Text.literal(on ? "§ePhares allumés" : "§7Phares éteints"), true);
        } else if (!player.hasVehicle()) player.startRiding(this);
        return ActionResult.CONSUME;
    }

    @Override public boolean canHit() { return !isRemoved(); }

    @Override protected boolean canAddPassenger(Entity passenger) { return getPassengerList().isEmpty() && passenger instanceof PlayerEntity; }
    @Override protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        if (hasPassenger(passenger)) updater.accept(passenger, getX(), getY() + 0.82, getZ());
    }

    @Override public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (wiperSoundCooldown > 0) wiperSoundCooldown--;
        if (areWipersOn() && wiperSoundCooldown == 0) {
            getWorld().playSound(null, getX(), getY(), getZ(), SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(),
                    SoundCategory.NEUTRAL, 0.12f, 0.55f);
            wiperSoundCooldown = 16;
        }

        double vx = getVelocity().x, vz = getVelocity().z;
        double yawRadians = Math.toRadians(getYaw());
        double forwardSpeed = vx * -Math.sin(yawRadians) + vz * Math.cos(yawRadians);
        boolean drifting = false;
        if (getFirstPassenger() instanceof PlayerEntity driver) {
            float throttle = MathHelper.clamp(driver.forwardSpeed, -1.0f, 1.0f);
            float steering = MathHelper.clamp(driver.sidewaysSpeed, -1.0f, 1.0f);
            drifting = driver.isSprinting() && Math.abs(steering) > 0.15f && Math.abs(forwardSpeed) > 0.055;
            if (Math.abs(throttle) > 0.01f) {
                if (Math.signum(forwardSpeed) != Math.signum(throttle) && Math.abs(forwardSpeed) > 0.02) forwardSpeed *= BRAKE;
                else forwardSpeed += throttle * ACCELERATION;
                forwardSpeed = MathHelper.clamp(forwardSpeed, -MAX_REVERSE_SPEED, MAX_FORWARD_SPEED);
            } else forwardSpeed *= COAST;
            if (Math.abs(forwardSpeed) > 0.003 && Math.abs(steering) > 0.01f) {
                float scale = (float) MathHelper.clamp(Math.abs(forwardSpeed) / 0.12, 0.25, 1.0);
                setYaw(getYaw() - steering * scale * (forwardSpeed < 0 ? -1 : 1) * (drifting ? 4.2f : 2.4f));
            }
            yawRadians = Math.toRadians(getYaw());
            double fx = -Math.sin(yawRadians) * forwardSpeed, fz = Math.cos(yawRadians) * forwardSpeed;
            if (drifting) { vx = fx * 0.28 + vx * 0.72; vz = fz * 0.28 + vz * 0.72; }
            else { vx = fx; vz = fz; }
        } else { vx *= COAST; vz *= COAST; }
        double vy = getVelocity().y;
        if (!hasNoGravity() && !isOnGround()) vy = Math.max(vy - 0.04, -0.5);
        else if (isOnGround() && vy < 0) vy = 0;
        setVelocity(vx, vy, vz);
        move(MovementType.SELF, getVelocity());
        if (horizontalCollision) setVelocity(getVelocity().x * 0.35, getVelocity().y, getVelocity().z * 0.35);
    }
}
