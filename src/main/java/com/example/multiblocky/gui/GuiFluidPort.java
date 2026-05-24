package com.example.multiblocky.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import org.lwjgl.opengl.GL11;

/**
 * 流体 IO 方块固定 GUI。
 * 中央显示一个流体槽（从下往上填充），悬停显示流体名和容量。
 */
public class GuiFluidPort extends GuiContainer {

    private static final ResourceLocation TEXTURE =
        new ResourceLocation("multiblocky", "textures/gui/fluid.png");

    // 流体槽位置和尺寸 (根据 TUI: 位于 (79,11)，大小 18x64)
    private static final int TANK_X = 79, TANK_Y = 11, TANK_W = 18, TANK_H = 64;
    
    // 流体轮廓纹理位置（从 x=176 开始）
    private static final int OUTLINE_U = 176;
    private static final int OUTLINE_V = 0;
    private static final int OUTLINE_W = 16;
    private static final int OUTLINE_H = 62;

    private final ContainerFluidPort container;
    private final String titleKey;

    public GuiFluidPort(ContainerFluidPort container, String titleKey) {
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
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

        // 绘制流体
        FluidTank tank = container.getTank();
        if (tank != null) {
            FluidStack fluid = tank.getFluid();
            if (fluid != null && fluid.amount > 0) {
                int filled = (int) ((float) fluid.amount / tank.getCapacity() * TANK_H);
                if (filled > 0) {
                    IIcon icon = fluid.getFluid().getIcon(fluid);
                    if (icon != null) {
                        mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                        GL11.glColor4f(1F, 1F, 1F, 1F);
                        // 从底部往上绘制
                        int drawY = guiTop + TANK_Y + TANK_H - filled;
                        drawTexturedModelRectFromIcon(
                            guiLeft + TANK_X, drawY,
                            icon, TANK_W, filled);
                    }
                }
            }
            // 重新绑定 GUI 纹理并绘制槽框（覆盖在流体上）
            mc.getTextureManager().bindTexture(TEXTURE);
            drawTexturedModalRect(guiLeft + TANK_X, guiTop + TANK_Y,
                OUTLINE_U, OUTLINE_V, OUTLINE_W, OUTLINE_H);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.format(titleKey);
        fontRendererObj.drawString(title,
            (xSize - fontRendererObj.getStringWidth(title)) / 2, 6, 0x404040);
        fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 96 + 2, 0x404040);

        // 流体 Tooltip
        int relX = mouseX - guiLeft, relY = mouseY - guiTop;
        if (relX >= TANK_X && relX < TANK_X + TANK_W && relY >= TANK_Y && relY < TANK_Y + TANK_H) {
            FluidTank tank = container.getTank();
            if (tank != null) {
                FluidStack fs = tank.getFluid();
                String line = fs != null
                    ? fs.getLocalizedName() + ": " + fs.amount + " / " + tank.getCapacity() + " mB"
                    : "Empty / " + tank.getCapacity() + " mB";
                drawCreativeTabHoveringText(line, relX, relY);
            }
        }
    }
}
