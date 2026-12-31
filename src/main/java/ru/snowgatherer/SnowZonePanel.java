package ru.snowgatherer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

public class SnowZonePanel extends Screen {
    public SnowZonePanel() {
        super(Text.literal("SnowGatherer — сбор снега"));
    }

    @Override
    protected void init() {
        int x = (width - 300) / 2;
        int y = 50;

        addDrawableChild(ButtonWidget.builder(Text.literal("Угол 1"), b -> {
            if (client.player != null) ZoneManager.corner1 = client.player.getBlockPos();
        }).dimensions(x, y, 90, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Угол 2"), b -> {
            if (client.player != null) ZoneManager.corner2 = client.player.getBlockPos();
        }).dimensions(x + 105, y, 90, 20).build());

        // берём ближайшего жителя в 5 блоках — целиться не нужно
        addDrawableChild(ButtonWidget.builder(Text.literal("NPC"), b -> {
            if (client.player == null || client.world == null) return;
            VillagerEntity best = null;
            double bestD = 25;
            for (VillagerEntity v : client.world.getEntitiesByClass(
                    VillagerEntity.class,
                    new Box(client.player.getBlockPos()).expand(5), e -> true)) {
                double d = v.squaredDistanceTo(client.player);
                if (d < bestD) { bestD = d; best = v; }
            }
            if (best != null) {
                ZoneManager.npcId = best.getUuid();
                ZoneManager.npcName = best.getName().getString();
            }
        }).dimensions(x + 210, y, 90, 20).build());

        y += 28;
        addDrawableChild(ButtonWidget.builder(
                        Text.literal(toggle("Ломать слои", ZoneManager.breakLayers)), b -> {
                    ZoneManager.breakLayers = !ZoneManager.breakLayers;
                    b.setMessage(Text.literal(toggle("Ломать слои", ZoneManager.breakLayers)));
                }).dimensions(x, y, 145, 20).build());

        addDrawableChild(ButtonWidget.builder(
                        Text.literal(toggle("Ломать блоки", ZoneManager.breakBlocks)), b -> {
                    ZoneManager.breakBlocks = !ZoneManager.breakBlocks;
                    b.setMessage(Text.literal(toggle("Ломать блоки", ZoneManager.breakBlocks)));
                }).dimensions(x + 155, y, 145, 20).build());

        y += 28;
        addDrawableChild(ButtonWidget.builder(
                        Text.literal(toggle("Плашка", ZoneManager.overlay)), b -> {
                    ZoneManager.overlay = !ZoneManager.overlay;
                    b.setMessage(Text.literal(toggle("Плашка", ZoneManager.overlay)));
                }).dimensions(x + 155, y, 145, 20).build());

        y += 30;
        addDrawableChild(ButtonWidget.builder(
                        Text.literal(ZoneManager.running ? "■ Стоп" : "▶ Старт"), b -> {
                    ZoneManager.running = !ZoneManager.running;
                    b.setMessage(Text.literal(ZoneManager.running ? "■ Стоп" : "▶ Старт"));
                }).dimensions(x, y, 145, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(x + 155, y, 145, 20).build());
    }

    private String toggle(String label, boolean on) {
        return label + ": " + (on ? "да" : "нет");
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = (width - 300) / 2;
        ctx.fill(x - 12, 28, x + 312, height - 28, 0xE0101018);
        ctx.fill(x - 12, 28, x + 312, 40, 0xFF7A3CFF);
        ctx.drawTextWithShadow(textRenderer, title, x, 32, 0xFFC9A6FF);

        String zone = ZoneManager.zoneReady()
                ? "Зона: " + ZoneManager.fmt(ZoneManager.corner1)
                + " → " + ZoneManager.fmt(ZoneManager.corner2)
                : "Зона: не задана (нажмите Угол 1 и Угол 2)";
        String npc = ZoneManager.npcId == null
                ? "NPC: не выбран (встаньте к жителю вплотную и жмите NPC)"
                : "NPC: " + ZoneManager.npcName;
        String status = ZoneManager.running ? "● включён" : "○ выключен";

        ctx.drawTextWithShadow(textRenderer, Text.literal(zone), x, 90, 0xFFB0B0B8);
        ctx.drawTextWithShadow(textRenderer, Text.literal(npc), x, 104, 0xFFB0B0B8);
        ctx.drawTextWithShadow(textRenderer, Text.literal(status), x + 250, 32,
                ZoneManager.running ? 0xFF55FF55 : 0xFF888888);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
