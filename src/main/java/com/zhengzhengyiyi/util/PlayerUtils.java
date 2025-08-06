package com.zhengzhengyiyi.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class PlayerUtils {

    public static BlockPos getBlockInFrontOfPlayer(PlayerEntity player) {
        Vec3d playerPos = player.getPos();

        float yaw = player.getYaw();

        double reachDistance = 5.0;
        double dx = -Math.sin(Math.toRadians(yaw)) * reachDistance;
        double dz = Math.cos(Math.toRadians(yaw)) * reachDistance;

        double x = playerPos.x + dx;
        double z = playerPos.z + dz;
        double y = playerPos.y;

        BlockPos blockPos = new BlockPos((int)x, (int)y, (int)z);

        return blockPos;
    }
}