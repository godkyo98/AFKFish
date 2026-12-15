package Kyo.afkfish.monitor;

import Kyo.afkfish.AFKFish;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FishMonitorMPMotion implements FishMonitorMP {

  // Minecraft 26.4 ClientboundSetEntityMotionPacket.movement() uses blocks/tick (Vec3) rather than legacy x8000 ints.
  public static final double PACKET_MOTION_Y_THRESHOLD = -0.04375D;

  // Tolerance for tiny residual horizontal motion or LP_STREAM_CODEC quantization.
  public static final double PACKET_MOTION_XZ_THRESHOLD = 0.01D;

  // Start catching fish after a 1 second threshold of rising in water.
  public static final int START_CATCHING_AFTER_THRESHOLD = 1000;

  // True if the bobber is in the water.
  private boolean hasHitWater = false;

  // Time at which bobber begins to rise in the water.
  // 0 if the bobber has not rose in the water yet.
  private long bobberRiseTimestamp = 0;

  @Override
  public void hookTick(
    AFKFish afkFish,
    Minecraft minecraft,
    FishingHook hook
  ) {
    if (
      hook.isInWater() ||
      worldContainsWater(hook.level(), hook.getBoundingBox())
    ) {
      hasHitWater = true;
    }
  }

  @Override
  public void handleHookRemoved() {
    hasHitWater = false;
    bobberRiseTimestamp = 0;
  }

  @Override
  public void handlePacket(
    AFKFish afkFish,
    Packet<?> packet,
    Minecraft minecraft
  ) {
    if (packet instanceof ClientboundSetEntityMotionPacket velocityPacket) {
      if (
        minecraft != null &&
        minecraft.player != null &&
        minecraft.player.fishing != null &&
        minecraft.player.fishing.getId() == velocityPacket.id()
      ) {
        Vec3 velocity = velocityPacket.movement();

        // Wait until the bobber rises in water before tracking bite tugs.
        if (
          hasHitWater &&
          bobberRiseTimestamp == 0 &&
          velocity.y() > 0.0D
        ) {
          bobberRiseTimestamp = afkFish.timeMillis;
        }

        if (hasHitWater && bobberRiseTimestamp != 0) {
          long timeInWater = afkFish.timeMillis - bobberRiseTimestamp;
          if (
            timeInWater > START_CATCHING_AFTER_THRESHOLD &&
            Math.abs(velocity.x()) < PACKET_MOTION_XZ_THRESHOLD &&
            Math.abs(velocity.z()) < PACKET_MOTION_XZ_THRESHOLD &&
            velocity.y() < PACKET_MOTION_Y_THRESHOLD
          ) {
            afkFish.catchFish();
            this.handleHookRemoved();
          }
        }
      }
    }
  }

  public static boolean worldContainsWater(Level world, AABB box) {
    int minX = Mth.floor(box.minX);
    int maxX = Mth.ceil(box.maxX);
    int minY = Mth.floor(box.minY);
    int maxY = Mth.ceil(box.maxY);
    int minZ = Mth.floor(box.minZ);
    int maxZ = Mth.ceil(box.maxZ);
    return BlockPos
      .betweenClosedStream(minX, minY, minZ, maxX - 1, maxY - 1, maxZ - 1)
      .anyMatch(blockPos -> world.getFluidState(blockPos).is(FluidIds.WATER));
  }
}
