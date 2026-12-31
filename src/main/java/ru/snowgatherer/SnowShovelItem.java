package ru.snowgatherer;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SnowShovelItem extends Item {
    public SnowShovelItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        BlockPos center = context.getBlockPos();
        PlayerEntity player = context.getPlayer();
        int removed = 0;

        for (BlockPos p : BlockPos.iterate(center.add(-1, -1, -1), center.add(1, 1, 1))) {
            BlockState s = world.getBlockState(p);
            if (s.isOf(Blocks.SNOW) || s.isOf(Blocks.SNOW_BLOCK)) {
                world.breakBlock(p, true, player);
                removed++;
                if (removed >= 9) break;
            }
        }

        if (removed > 0 && player != null) {
            context.getStack().damage(1, player,
                    p -> p.sendToolBreakStatus(context.getHand()));
            world.playSound(null, center, SoundEvents.BLOCK_SNOW_BREAK,
                    SoundCategory.BLOCKS, 1.0f, 1.0f);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }
}
