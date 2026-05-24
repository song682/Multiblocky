package com.example.multiblocky.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 物品 IO 方块固定 GUI（物品输入 / 物品输出共用）。
 * 根据槽位数量自动选择对应纹理：basic/advanced/super/ultra/ultimate
 */
public class GuiItemPort extends GuiContainer {

    private static final ResourceLocation TEXTURE_BASIC =
        new ResourceLocation("multiblocky", "textures/gui/item_basic.png");
    private static final ResourceLocation TEXTURE_ADVANCED =
        new ResourceLocation("multiblocky", "textures/gui/item_advanced.png");
    private static final ResourceLocation TEXTURE_SUPER =
        new ResourceLocation("multiblocky", "textures/gui/item_super.png");
    private static final ResourceLocation TEXTURE_ULTRA =
        new ResourceLocation("multiblocky", "textures/gui/item_ultra.png");
    private static final ResourceLocation TEXTURE_ULTIMATE =
        new ResourceLocation("multiblocky", "textures/gui/item_ultimate.png");

    private final IInventory tile;
    private final String titleKey;
    private final int slotCount;
    private ResourceLocation currentTexture;
    private int inventoryStartY; // Inventory 起始 Y 坐标

    public GuiItemPort(Container container, IInventory tile, String titleKey) {
        super(container);
        this.tile     = tile;
        this.titleKey = titleKey;
        this.slotCount = tile.getSizeInventory();
        this.xSize = 176;
        this.ySize = 166;
        
        // 根据槽位数量选择纹理和 Inventory 位置
        if (slotCount <= 1) {
            currentTexture = TEXTURE_BASIC;
            inventoryStartY = 50;
        } else if (slotCount <= 5) {
            currentTexture = TEXTURE_ADVANCED;
            inventoryStartY = 50;
        } else if (slotCount <= 9) {
            currentTexture = TEXTURE_SUPER;
            inventoryStartY = 50;
        } else if (slotCount <= 18) {
            currentTexture = TEXTURE_ULTRA;
            inventoryStartY = 68;
        } else {
            currentTexture = TEXTURE_ULTIMATE;
            inventoryStartY = 83;
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(currentTexture);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format(titleKey);
        fontRendererObj.drawString(title,
            (xSize - fontRendererObj.getStringWidth(title)) / 2, 6, 0x404040);
        
        // Inventory 标题位置根据槽位数量调整
        fontRendererObj.drawString(
            I18n.format("container.inventory"), 8, inventoryStartY - 12, 0x404040);
    }
}
