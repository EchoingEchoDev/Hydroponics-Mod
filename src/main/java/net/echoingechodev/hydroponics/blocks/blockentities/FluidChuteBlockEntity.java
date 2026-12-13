package net.echoingechodev.hydroponics.blocks.blockentities;

import net.echoingechodev.hydroponics.Config;
import net.echoingechodev.hydroponics.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

import static net.echoingechodev.hydroponics.blocks.blockentities.ModBlockEntitieTypes.FLUID_CHUTE_ENTITY_TYPE;

public class FluidChuteBlockEntity extends BlockEntity {
    private static int fill_capacity = Config.FLUID_CHUTE_FILLCAPACITY.get();
    private static int max_transfer = Config.FLUID_CHUTE_TRANSFERRATE.get();
    private static int ticks_per_action = Config.FLUID_CHUTE_TICKRATE.get();

    private FluidTank tank = new FluidTank(fill_capacity) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isFluidValid(FluidStack stack) {
            if (stack.is(ModTags.Fluids.HYDROPONIC_GROWTH_FLUID)) {
                return true;
            }
            return false;
        }
    };
    private int tick_count = 0;

    public FluidChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(FLUID_CHUTE_ENTITY_TYPE.get(), pos, blockState);
    }

    public FluidChuteBlockEntity(BlockPos pos, BlockState blockState) {
        super(FLUID_CHUTE_ENTITY_TYPE.get(), pos, blockState);
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        if (side != Direction.UP && side != Direction.DOWN) {
            return null;
        } else {
            return this.tank;
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FluidChuteBlockEntity blockEntity) {
        if (!level.isClientSide()) {
            if (blockEntity.tick_count % ticks_per_action == 0) {
                BlockState blockAbove = level.getBlockState(pos.above());
                BlockState blockBelow = level.getBlockState(pos.below());
                // Take from above
                // Try taking source blocks
                if (blockAbove.getFluidState().getType() != Fluids.EMPTY) {
                    FluidState fluidAbove = blockAbove.getFluidState();
                    if (fluidAbove.isSource()) {
                        FluidStack fluidStack = new FluidStack(fluidAbove.getType(), FluidType.BUCKET_VOLUME);
                        if (blockAbove.getBlock() instanceof BucketPickup bucketPickup && blockEntity.fluidFitsInTank(fluidStack)) {
                            int amount = blockEntity.getTank().fill(fluidStack, IFluidHandler.FluidAction.SIMULATE);
                            if (blockEntity.tankHasSpace(amount)) {
                                ItemStack bucket = bucketPickup.pickupBlock(null, level, pos.above(), blockAbove);
                                if (!bucket.isEmpty()) {
                                    // Successful
                                    blockEntity.getTank().fill(fluidStack, IFluidHandler.FluidAction.EXECUTE);

                                }
                            }
                        }
                    }
                }
                // Try taking from Fluid container above
                if (FluidUtil.getFluidHandler(level, pos.above(), Direction.DOWN).isPresent()) {
                    FluidStack fluidStack = FluidUtil.tryFluidTransfer(
                            FluidUtil.getFluidHandler(level, pos, Direction.UP).get(),
                            FluidUtil.getFluidHandler(level, pos.above(), Direction.DOWN).get(), max_transfer, false);
                    int amount = fluidStack.getAmount();
                    if (amount > 0) {
                        FluidUtil.tryFluidTransfer(
                                FluidUtil.getFluidHandler(level, pos, Direction.UP).get(),
                                FluidUtil.getFluidHandler(level, pos.above(), Direction.DOWN).get(), amount, true);
                    }
                }

                // Push downward
                if (!blockEntity.getTank().isEmpty()) {
                    // Try placing fluid if below is empty
                    if (blockBelow.is(BlockTags.AIR)) {
                        FluidStack fluidStack = blockEntity.getTank().getFluid();
                        if (fluidStack.getAmount() >= 1000) {
                            if (fluidStack.getFluidType().canBePlacedInLevel(level, pos.below(), fluidStack)) {
                                FluidUtil.tryPlaceFluid(null, level, null, pos.below(), blockEntity.getTank(), fluidStack);
                            }
                        }
                    }
                    // Try filling Fluid container below
                    if (FluidUtil.getFluidHandler(level, pos.below(), Direction.UP).isPresent()) {
                        FluidStack fluidStack = FluidUtil.tryFluidTransfer(
                                FluidUtil.getFluidHandler(level, pos.below(), Direction.UP).get(),
                                FluidUtil.getFluidHandler(level, pos, Direction.DOWN).get(), max_transfer, false);
                        int amount = fluidStack.getAmount();
                        if (amount > 0) {
                            FluidUtil.tryFluidTransfer(
                                    FluidUtil.getFluidHandler(level, pos.below(), Direction.UP).get(),
                                    FluidUtil.getFluidHandler(level, pos, Direction.DOWN).get(), amount, true);
                        }
                    }
                }
                blockEntity.tick_count = 0;
            } else {
                blockEntity.tick_count++;
            }
        }
    }

    public FluidTank getTank() {
        return this.tank;
    }

    public boolean fluidFitsInTank(FluidStack fluidStack) {
        if (this.tank.isEmpty()) {
            return true;
        }

        if (this.tank.isFluidValid(fluidStack)) {
            if (this.tank.getSpace() >= fluidStack.getAmount()) {
                return true;
            }
        }
        return false;
    }

    public boolean tankHasSpace(int amount) {
        if (tank.getFluidAmount() + amount <= fill_capacity) {
            return true;
        } else {
            return false;
        }
    }

    /* SAVING & SNYC */

    public static void updateFromConfig() {
        fill_capacity = Config.FLUID_CHUTE_FILLCAPACITY.get();
        max_transfer = Config.FLUID_CHUTE_TRANSFERRATE.get();
        ticks_per_action = Config.FLUID_CHUTE_TICKRATE.get();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound(("Tank")));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookupProvider) {
        super.handleUpdateTag(tag, lookupProvider);
        tank.readFromNBT(lookupProvider, tag.getCompound(("Tank")));
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
}
