package dev.anomz.retrohandhelds.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A thin TV that hangs on a wall, {@link #DEPTH} pixels deep at the back of its block. Flat TVs join
 * into big screens like {@link TvBlock}s, but not with them.
 */
public class FlatTvBlock extends TvBlock {
    public static final MapCodec<FlatTvBlock> CODEC = simpleCodec(FlatTvBlock::new);
    /** How deep the panel is, in pixels. */
    public static final int DEPTH = 2;
    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
            Direction.NORTH, box(0, 0, 16 - DEPTH, 16, 16, 16),
            Direction.SOUTH, box(0, 0, 0, 16, 16, DEPTH),
            Direction.WEST, box(16 - DEPTH, 0, 0, 16, 16, 16),
            Direction.EAST, box(0, 0, 0, DEPTH, 16, 16));

    public FlatTvBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends FlatTvBlock> codec() {
        return CODEC;
    }

    /**
     * On the wall the player clicked. Clicking the edge of another flat TV puts the new one beside it on
     * the same wall, so they join; clicking a floor or ceiling makes it face the player.
     */
    @Override
    protected Direction facingFor(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        BlockState clicked = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite()));
        if (clicked.is(this) && clicked.getValue(HorizontalDirectionalBlock.FACING).getAxis() != face.getAxis()) {
            return clicked.getValue(HorizontalDirectionalBlock.FACING);
        }
        return face.getAxis().isHorizontal() ? face : super.facingFor(context);
    }

    /** The picture is at the front of the panel, behind the middle of the block. */
    @Override
    public float screenOffset() {
        return DEPTH / 16f - 0.5f;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(HorizontalDirectionalBlock.FACING));
    }
}
