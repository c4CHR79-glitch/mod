package dev.c4chr79.rx7sakura.client.sound;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.sound.SoundCategory;

/** True-looped engine sample from deep-car-engine-rumble-c6ad3a0b.wav. */
public class Rx7EngineSound extends MovingSoundInstance {
    private final Rx7Entity car;

    public Rx7EngineSound(Rx7Entity car) {
        super(Rx7SakuraMod.RX7_ENGINE, SoundCategory.NEUTRAL, net.minecraft.util.math.random.Random.create());
        this.car = car;
        this.repeat = true;
        this.repeatDelay = 0;
        this.attenuationType = AttenuationType.LINEAR;
    }

    @Override
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (car.isRemoved() || client.player == null || !car.isEngineRunning()) {
            this.setDone();
            return;
        }

        this.x = car.getX();
        this.y = car.getY();
        this.z = car.getZ();

        double distance = client.player.squaredDistanceTo(car);
        if (distance > 24.0 * 24.0) {
            this.volume = 0.0f;
            return;
        }

        double horizontalSpeed = Math.sqrt(car.getVelocity().x * car.getVelocity().x
                + car.getVelocity().z * car.getVelocity().z);
        float speedFactor = (float) Math.max(0.08, Math.min(1.0, horizontalSpeed / 0.34));
        this.pitch = 0.78f + speedFactor * 0.55f;
        this.volume = 0.28f + speedFactor * 0.55f;
    }
}
