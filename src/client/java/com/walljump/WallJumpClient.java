package com.walljump;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class WallJumpClient implements ClientModInitializer {

    private static final float MAX_STAMINA = 100.0f;
    private static final float STAMINA_DRAIN_RATE = 1.5f;
    private static final float STAMINA_REGEN_RATE = 0.8f;
    private static final float WALL_SLIDE_SPEED = 0.06f;
    private static final float WALL_JUMP_HORIZONTAL = 0.45f;
    private static final float WALL_JUMP_VERTICAL = 0.55f;
    private static final int JUMP_COOLDOWN_TICKS = 5;
    private static final int DOUBLE_TAP_WINDOW = 10;

    private float stamina = MAX_STAMINA;
    private boolean wasAgainstWall = false;
    private boolean isWallClinging = false;
    private Direction wallDirection = null;
    private int jumpCooldown = 0;
    private int lastJumpTick = -100;
    private boolean wasJumpPressed = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        HudRenderCallback.EVENT.register(this::renderStaminaBar);
        WallJumpMod.LOGGER.info("Wall Jump client initialized!");
    }

    private void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        PlayerEntity player = client.player;

        if (jumpCooldown > 0) {
            jumpCooldown--;
        }

        Direction wall = getAdjacentWall(player);
        boolean againstWall = wall != null;
        boolean jumpPressed = client.options.jumpKey.isPressed();
        boolean sneakPressed = client.options.sneakKey.isPressed();
        boolean onGround = player.isOnGround();

        // Regenerate stamina when on ground
        if (onGround) {
            stamina = Math.min(MAX_STAMINA, stamina + STAMINA_REGEN_RATE);
            isWallClinging = false;
            wasAgainstWall = false;
        }

        // Handle wall mechanics when in air
        if (!onGround && againstWall && stamina > 0) {
            wallDirection = wall;

            // Detect double-tap jump for wall jump
            if (jumpPressed && !wasJumpPressed) {
                int currentTick = (int) client.world.getTime();
                if (currentTick - lastJumpTick <= DOUBLE_TAP_WINDOW && jumpCooldown == 0) {
                    // Execute wall jump
                    performWallJump(player, wall);
                    jumpCooldown = JUMP_COOLDOWN_TICKS;
                    isWallClinging = false;
                }
                lastJumpTick = currentTick;
            }

            // Wall cling/slide when holding sneak
            if (sneakPressed && stamina > 0) {
                isWallClinging = true;

                // Slow down fall (wall slide)
                Vec3d velocity = player.getVelocity();
                if (velocity.y < -WALL_SLIDE_SPEED) {
                    player.setVelocity(velocity.x, -WALL_SLIDE_SPEED, velocity.z);
                }

                // Drain stamina while clinging
                stamina -= STAMINA_DRAIN_RATE;
                if (stamina < 0) stamina = 0;
            } else {
                isWallClinging = false;
            }

            wasAgainstWall = true;
        } else if (!againstWall) {
            isWallClinging = false;
            wallDirection = null;
        }

        wasJumpPressed = jumpPressed;
    }

    private void performWallJump(PlayerEntity player, Direction wall) {
        if (stamina < 15) return; // Minimum stamina required

        // Get the direction away from the wall
        Vec3d jumpDir = new Vec3d(wall.getOpposite().getOffsetX(), 0, wall.getOpposite().getOffsetZ());

        // Calculate new velocity
        double vx = jumpDir.x * WALL_JUMP_HORIZONTAL;
        double vy = WALL_JUMP_VERTICAL;
        double vz = jumpDir.z * WALL_JUMP_HORIZONTAL;

        // Add forward momentum based on player facing
        Vec3d look = player.getRotationVec(1.0F);
        vx += look.x * 0.15;
        vz += look.z * 0.15;

        player.setVelocity(vx, vy, vz);
        player.velocityModified = true;

        // Consume stamina
        stamina -= 20;
        if (stamina < 0) stamina = 0;

        // Play jump sound
        player.playSound(net.minecraft.sound.SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.5f, 1.2f);
    }

    private Direction getAdjacentWall(PlayerEntity player) {
        Box playerBox = player.getBoundingBox();
        double checkDistance = 0.1;

        // Check each horizontal direction
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            Box checkBox = playerBox.offset(
                dir.getOffsetX() * checkDistance,
                0,
                dir.getOffsetZ() * checkDistance
            );

            // Check if there's a solid block in this direction
            BlockPos checkPos = BlockPos.ofFloored(
                player.getX() + dir.getOffsetX() * 0.6,
                player.getY() + 0.5,
                player.getZ() + dir.getOffsetZ() * 0.6
            );

            if (player.getWorld().getBlockState(checkPos).isSolidBlock(player.getWorld(), checkPos)) {
                return dir;
            }

            // Also check slightly higher
            BlockPos checkPosHigh = checkPos.up();
            if (player.getWorld().getBlockState(checkPosHigh).isSolidBlock(player.getWorld(), checkPosHigh)) {
                return dir;
            }
        }

        return null;
    }

    private void renderStaminaBar(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;

        // Only show stamina bar when relevant (in air, near wall, or stamina not full)
        if (client.player.isOnGround() && stamina >= MAX_STAMINA) return;

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        // Position above hotbar, left side
        int barWidth = 80;
        int barHeight = 6;
        int x = screenWidth / 2 - barWidth - 10;
        int y = screenHeight - 45;

        // Background
        context.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0x80000000);

        // Stamina bar
        float staminaPercent = stamina / MAX_STAMINA;
        int fillWidth = (int) (barWidth * staminaPercent);

        // Color gradient from green to yellow to red
        int color;
        if (staminaPercent > 0.5f) {
            color = 0xFF00FF00; // Green
        } else if (staminaPercent > 0.25f) {
            color = 0xFFFFFF00; // Yellow
        } else {
            color = 0xFFFF4400; // Red-orange
        }

        context.fill(x, y, x + fillWidth, y + barHeight, color);

        // Wall cling indicator
        if (isWallClinging) {
            context.fill(x - 5, y, x - 2, y + barHeight, 0xFF00FFFF);
        }
    }
}
