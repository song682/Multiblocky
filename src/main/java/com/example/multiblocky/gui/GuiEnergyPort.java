package com.example.multiblocky.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 能量 IO 方块固定 GUI。
 * 中央显示能量条（从下往上填充），悬停显示 RF 数值。
 */
public class GuiEnergyPort extends GuiContainer {

    private static final ResourceLocation TEXTURE =
        new ResourceLocation("multiblocky", "textures/gui/energy.png");

    // 能量槽位置和尺寸 (根据 TUI: Energy_Slot 位于 (82,11) 大小 10x61)
    private static final int SLOT_X = 82, SLOT_Y = 11, SLOT_W = 10, SLOT_H = 61;
    
    // 能量条位置和尺寸 (根据 TUI: Energy_Bar 位于 (176,0) 大小 8x59)
    private static final int BAR_U = 176, BAR_V = 0, BAR_W = 8, BAR_H = 59;
    private static final int BAR_X = SLOT_X + 1, BAR_Y = SLOT_Y + 1; // 在槽内部

    private final ContainerEnergyPort container;
    private final String titleKey;

    public GuiEnergyPort(ContainerEnergyPort container, String titleKey) {
        super(container);
        this.container = container;
        this.titleKey  = titleKey;
        this.xSize     = 176;
        this.ySize     = 166;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(TEXTURE);
        // GUI 背景
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

        // 能量槽背景
        drawTexturedModalRect(guiLeft + SLOT_X, guiTop + SLOT_Y, 0, 0, SLOT_W, SLOT_H);

        // 能量条填充
        ContainerEnergyPort.EnergyPortHolder tile = container.getTile();
        int max = tile.getMaxEnergyStored();
        if (max > 0) {
            int filled = (int) ((float) tile.getEnergyStored() / max * BAR_H);
            if (filled > 0) {
                drawTexturedModalRect(
                    guiLeft + BAR_X, guiTop + BAR_Y + BAR_H - filled,
                    BAR_U, BAR_V + BAR_H - filled,
                    BAR_W, filled);
            }
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format(titleKey);
        fontRendererObj.drawString(title,
            (xSize - fontRendererObj.getStringWidth(title)) / 2, 6, 0x404040);
        fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 96 + 2, 0x404040);

        // 能量 Tooltip
        int relX = mouseX - guiLeft, relY = mouseY - guiTop;
        if (relX >= SLOT_X && relX < SLOT_X + SLOT_W && relY >= SLOT_Y && relY < SLOT_Y + SLOT_H) {
            ContainerEnergyPort.EnergyPortHolder tile = container.getTile();
            String text = String.format("%d / %d " + I18n.format("gui.text.energy_unit"), 
                tile.getEnergyStored(), tile.getMaxEnergyStored());
            drawCreativeTabHoveringText(text, relX, relY);
        }
    }
}
