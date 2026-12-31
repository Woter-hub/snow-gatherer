package ru.snowgatherer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ShovelItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;

public class SnowGathererClient implements ClientModInitializer {
    private static KeyBinding openPanel;
    private int cooldown = 0;
    private BlockPos lastTarget = null;

    @Override
    public void onInitializeClient() {
        openPanel = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.snowgatherer.panel", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPanel.wasPressed()) {
                client.setScreen(new SnowZonePanel());
            }
            if (ZoneManager.running && ZoneManager.zoneReady()) {
                if (cooldown > 0) { cooldown--; return; }
                tickGather(client);
                cooldown = 3;
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            if (!ZoneManager.overlay || !ZoneManager.running) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;
            String s = "◆ Собрано: " + ZoneManager.collected + " · работает";
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(s),
                    6, mc.getWindow().getScaledHeight() - 24, 0xFFB58CFF);
        });
    }

    private void tickGather(MinecraftClient client) {
        if (client.player == null || client.world == null
                || client.interactionManager == null) return;
        // автосбор работает только с лопатой в руке — любой, включая алмазную
        if (!(client.player.getMainHandStack().getItem() instanceof ShovelItem)) return;

        Box zone = ZoneManager.zone();
        BlockPos min = BlockPos.ofFloored(zone.minX, zone.minY, zone.minZ);
        BlockPos max = BlockPos.ofFloored(zone.maxX, zone.maxY, zone.maxZ);

        // работаем только пока игрок рядом с зоной
        if (!zone.expand(5).contains(client.player.getEntityPos())) return;

        int hit = 0;
        for (BlockPos p : BlockPos.iterate(min, max)) {
            if (hit >= 6) break;
            // сервер разрешает ломать блоки не дальше ~5 блоков от игрока
            if (!client.player.getEntityPos().isInRange(p.toCenterPos(), 5.0)) continue;
            BlockState s = client.world.getBlockState(p);
            boolean layer = s.isOf(Blocks.SNOW);
            boolean block = s.isOf(Blocks.SNOW_BLOCK);
            if (layer && !ZoneManager.breakLayers) continue;
            if (block && !ZoneManager.breakBlocks) continue;
            if (!layer && !block) continue;

            // «прицеливание»: новый блок — удар, тот же блок — продолжение копания
            if (!p.equals(lastTarget)) {
                client.interactionManager.attackBlock(p, Direction.DOWN);
                lastTarget = p.toImmutable();
            } else {
                client.interactionManager.updateBlockBreakingProgress(p, Direction.DOWN);
            }
            client.player.swingHand(Hand.MAIN_HAND);
            hit++;
            ZoneManager.collected++;
        }
        if (hit == 0) lastTarget = null;

        // приветствие прорабу: сердечки, пока он рядом
        if (ZoneManager.npcId != null) {
            Box search = new Box(client.player.getBlockPos()).expand(16);
            for (VillagerEntity v : client.world.getEntitiesByClass(
                    VillagerEntity.class, search,
                    e -> e.getUuid().equals(ZoneManager.npcId))) {
                if (client.player.getEntityPos().isInRange(v.getEntityPos(), 6)
                        && client.world.getRandom().nextInt(20) == 0) {
                    client.particleManager.addParticle(ParticleTypes.HEART,
                            v.getX(), v.getY() + 2.0, v.getZ(),
                            0, 0.05, 0);
                }
                break;
            }
        }
    }
}
