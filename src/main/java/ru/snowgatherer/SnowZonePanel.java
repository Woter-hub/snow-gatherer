package ru.snowgatherer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;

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

        addDrawableChild(ButtonWidget.builder(Text.literal("NPC"), b -> {
            if (client.crosshairTarget instanceof EntityHitResult hit
                    && hit.getEntity() instanceof VillagerEntity v) {
                ZoneManager.npcId = v.getUuid();
                ZoneManager.npcName = v.getName().getString();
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
        ButtonWidget startStop = addDrawableChild(ButtonWidget.builder(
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
                ? "NPC: не выбран (смотрите на жителя и жмите NPC)"
                : "NPC: " + ZoneManager.npcName;
        String status = ZoneManager.running ? "● включён" : "○ выключен";

        ctx.drawTextWithShadow(textRenderer, Text.literal(zone), x, 90, 0xFFB0B0B8);
        ctx.drawTextWithShadow(textRenderer, Text.literal(npc), x, 104, 0xFFB0B0B8);
        ctx.drawTextWithShadow(textRenderer, Text.literal(status), x + 250, 32,
                ZoneManager.running ? 0xFF55FF55 : 0xFF888888);
        super.render(mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
