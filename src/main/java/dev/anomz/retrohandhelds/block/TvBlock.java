package dev.anomz.retrohandhelds.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Shows the game of a running console it touches. TVs facing the same way in a filled rectangle
 * act as one big screen. The picture is drawn on the client only, so the block holds no data.
 * The connection properties hide the bezel on sides where another TV facing the same way continues
 * the screen, so walls of TVs look seamless. Left and right are as seen from the front.
 */
public class TvBlock extends BaseEntityBlock {
    public static final MapCodec<TvBlock> CODEC = simpleCodec(TvBlock::new);
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    public TvBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(UP, false).setValue(DOWN, false).setValue(LEFT, false).setValue(RIGHT, false));
    }

    @Override
    protected MapCodec<? extends TvBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, UP, DOWN, LEFT, RIGHT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, facingFor(context));
        return connect(state, context.getLevel(), context.getClickedPos());
    }

    /** Which way a newly placed TV faces. */
    protected Direction facingFor(BlockPlaceContext context) {
        return context.getHorizontalDirection().getOpposite();
    }

    /** How far in front of the middle of the block the screen is, in blocks. */
    public float screenOffset() {
        return 0.5f;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return connect(state, level, pos);
    }

    private static BlockState connect(BlockState state, BlockGetter level, BlockPos pos) {
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        // Seen from the front, the viewer's right is the TV's counter-clockwise side (as in TvLayout).
        Direction right = facing.getCounterClockWise();
        return state
                .setValue(UP, continues(level, pos.above(), state))
                .setValue(DOWN, continues(level, pos.below(), state))
                .setValue(LEFT, continues(level, pos.relative(right.getOpposite()), state))
                .setValue(RIGHT, continues(level, pos.relative(right), state));
    }

    private static boolean continues(BlockGetter level, BlockPos pos, BlockState state) {
        return sameScreen(level.getBlockState(pos), state);
    }

    /** Whether two touching blocks can be part of one screen: the same kind of TV, facing the same way. */
    static boolean sameScreen(BlockState other, BlockState tv) {
        return other.is(tv.getBlock())
                && other.getValue(HorizontalDirectionalBlock.FACING) == tv.getValue(HorizontalDirectionalBlock.FACING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TvBlockEntity(pos, state);
    }
}
