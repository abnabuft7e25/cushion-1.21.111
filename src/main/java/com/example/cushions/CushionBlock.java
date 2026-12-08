package com.example.cushions;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class CushionBlock extends Block {
    public static final MapCodec<CushionBlock> CODEC = createCodec(CushionBlock::new);
    private static final VoxelShape SHAPE = Block.createCuboidShape(2, 0, 2, 14, 4, 14);

    // If you sit too high or too low, change this number (in blocks).
    private static final double SEAT_Y_OFFSET = -1.2;

    public CushionBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends Block> getCodec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient()) return ActionResult.SUCCESS;
        if (player.hasVehicle() || player.isSneaking()) return ActionResult.PASS;

        ArmorStandEntity seat = new ArmorStandEntity(world,
                pos.getX() + 0.5, pos.getY() + 0.25 + SEAT_Y_OFFSET + 1.0, pos.getZ() + 0.5);
        seat.setInvisible(true);
        seat.setNoGravity(true);
        seat.addCommandTag(CushionsMod.SEAT_TAG);
        world.spawnEntity(seat);
        CushionsMod.SEATS.add(seat);
        player.startRiding(seat);
        return ActionResult.SUCCESS;
    }
}
