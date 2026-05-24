package com.example.multiblocky.gui;

import com.example.multiblocky.MultiBlocky;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/**
 * 蓝图创建GUI界面（物品级GUI，由绑定棒打开）
 * 
 * 布局（根据设计稿）：
 * - (24,18) 110x16 名称输入框
 * - (24,41) 18x18 催化剂输入槽
 * - (62,41) 18x18 纸张输入槽
 * - (80,41) 18x18 蓝色染料输入槽
 * - (134,41) 18x18 蓝图输出槽
 * 
 * 纹理128x128:
 * - (0,166) 110x16 输入框高亮
 * - (0,182) 110x16 输入框普通
 * - (176,0) 16x16 x4 物品占位符图标
 */
public class GuiBlueprintCreator extends GuiContainer {
    
    private static final ResourceLocation TEXTURE = new ResourceLocation(
        MultiBlocky.MODID, "textures/gui/blueprint_creator.png");
    
    private final ContainerBlueprintCreator container;
    private GuiTextField nameField;
    
    public GuiBlueprintCreator(ContainerBlueprintCreator container) {
        super(container);
        this.container = container;
        this.xSize = 176;
        this.ySize = 166;
    }
    
    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        
        // 创建名称输入框 (24, 18) 110x16
        nameField = new GuiTextField(fontRendererObj, guiLeft + 24, guiTop + 18, 110, 16);
        nameField.setMaxStringLength(32);
        nameField.setFocused(true);
        nameField.setEnableBackgroundDrawing(true);
    }
    
    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }
    
    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (nameField.textboxKeyTyped(typedChar, keyCode)) {
            return;
        }
        
        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.mc.thePlayer.closeScreen();
            return;
        }
        
        // 不让其他按键关闭GUI（如E键）
        if (keyCode != Keyboard.KEY_E) {
            super.keyTyped(typedChar, keyCode);
        }
    }
    
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        nameField.mouseClicked(mouseX, mouseY, mouseButton);
    }
    
    @Override
    public void updateScreen() {
        super.updateScreen();
        nameField.updateCursorCounter();
    }
    
    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        this.drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        
        // 绘制名称输入框
        nameField.drawTextBox();
        
        // 绘制槽位上方的物品占位符图标
        renderSlotOverlays();
    }
    
    /**
     * 绘制每个Slot上方的物品占位符
     */
    private void renderSlotOverlays() {
        // 当槽位为空时绘制占位符图标
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        
        // 催化剂占位符 - 位置 (176, 0) 16x16
        if (container.getCraftInventory().getStackInSlot(ContainerBlueprintCreator.SLOT_CATALYST) == null) {
            this.drawTexturedModalRect(guiLeft + 24, guiTop + 41, 176, 0, 16, 16);
        }
        
        // 纸张占位符 - 位置 (176, 48) 16x16
        if (container.getCraftInventory().getStackInSlot(ContainerBlueprintCreator.SLOT_PAPER) == null) {
            this.drawTexturedModalRect(guiLeft + 62, guiTop + 41, 176, 48, 16, 16);
        }
        
        // 蓝色染料占位符 - 根据etfuturm是否加载选择不同纹理
        if (container.getCraftInventory().getStackInSlot(ContainerBlueprintCreator.SLOT_DYE) == null) {
            if (cpw.mods.fml.common.Loader.isModLoaded("etfuturm")) {
                // etfuturm 加载时使用 ITEM_DYE_BLUE (176, 16)
                this.drawTexturedModalRect(guiLeft + 80, guiTop + 41, 176, 16, 16, 16);
            } else {
                // 否则使用 ITEM_LAPIS (176, 32)
                this.drawTexturedModalRect(guiLeft + 80, guiTop + 41, 176, 32, 16, 16);
            }
        }
        
        // 蓝图占位符 - 位置 (176, 48) 16x16（纸张图标代替）
        if (container.getCraftInventory().getStackInSlot(ContainerBlueprintCreator.SLOT_OUTPUT) == null) {
            this.drawTexturedModalRect(guiLeft + 134, guiTop + 41, 176, 48, 16, 16);
        }
        
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
    
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        // 绘制"自定义该多方块机器名称："文本
        fontRendererObj.drawString(I18n.format("gui.blueprint_creator.name_label"), 24, 6, 0x404040);
    }
    
    /**
     * 获取名称输入框的文本
     */
    public String getMachineName() {
        return nameField != null ? nameField.getText() : "";
    }
}
