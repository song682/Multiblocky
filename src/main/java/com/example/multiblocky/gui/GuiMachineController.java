package com.example.multiblocky.gui;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.network.PacketToggleMachine;
import com.example.multiblocky.tile.TileMachineController;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * 机器控制器 GUI - 由 JSON 配置驱动。
 *
 * <h3>纹理布局（与 GuiConfig 约定一致，默认 256×256）：</h3>
 * <pre>
 *   [0, 0]                → GUI 背景（width × height）
 *   [width, texOff]       → 动态元素背景（按渲染顺序每 el.height 排列）
 *   [width+el.width, ...] → 对应填充图
 *   [width+32, 0]         → 状态图标（formed）
 *   [width+32+el.width,0] → 状态图标（unformed）
 * </pre>
 */
public class GuiMachineController extends GuiContainer {

    private final TileMachineController tile;
    private final GuiConfig config;

    public GuiMachineController(Container container, TileMachineController tile) {
        super(container);
        this.tile   = tile;
        this.config = tile.getGuiConfig();
        this.xSize  = config.width;
        this.ySize  = config.height;
    }

    // ── 背景层 ────────────────────────────────────────────────────────────────
    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1F, 1F, 1F, 1F);
        mc.getTextureManager().bindTexture(config.texture);

        int gx = guiLeft, gy = guiTop;
        drawTexturedModalRect(gx, gy, 0, 0, config.width, config.height);

        // 如果结构未成形，只显示状态图标，其他都不渲染
        if (!tile.isFormed()) {
            for (GuiConfig.Element el : config.elements) {
                if (el.type == GuiConfig.ElementType.STATUS_ICON) {
                    renderStatusIcon(gx, gy, el, config.width);
                }
            }
            return;
        }

        int bgX   = config.width;   // 动态元素纹理 X 起点
        int texOff = 0;              // 当前动态元素的纹理 Y 起点（按渲染顺序递增）

        for (GuiConfig.Element el : config.elements) {
            switch (el.type) {
                case ENERGY_BAR:
                    renderEnergyBar(gx, gy, el, texOff, bgX);
                    texOff += el.height * 2; // 背景 + 填充各占 el.height
                    break;
                case PROGRESS_BAR:
                    renderProgressBar(gx, gy, el, texOff, bgX);
                    texOff += el.height * 2;
                    break;
                case STATUS_ICON:
                    renderStatusIcon(gx, gy, el, bgX);
                    break;
                case FLUID_TANK:
                    renderFluidTank(gx, gy, el, texOff, bgX);
                    texOff += el.height * 2;
                    break;
                case BUTTON:
                    renderButton(gx, gy, el);
                    break;
                // 文本类型不需要渲染背景，直接在前景层绘制
                default:
                    break;
            }
        }
    }

    // ── 前景层（标题 + Tooltip + 文本元素） ──────────────────────────────────────
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        // 标题始终显示
        String title = I18n.format("tile.multiblocky.machine_controller.name");
        fontRendererObj.drawString(title,
            (xSize - fontRendererObj.getStringWidth(title)) / 2, 6, 0x404040);

        // 如果结构未成形，不显示其他元素，只处理 tooltip
        if (!tile.isFormed()) {
            int relX = mouseX - guiLeft;
            int relY = mouseY - guiTop;
            
            for (GuiConfig.Element el : config.elements) {
                if (el.type == GuiConfig.ElementType.STATUS_ICON && isHovered(el, relX, relY)) {
                    List<String> tooltip = new ArrayList<String>();
                    tooltip.add(I18n.format("gui.machine.unformed"));
                    drawCreativeTabHoveringText(tooltip.get(0), relX, relY);
                }
            }
            return;
        }

        int relX = mouseX - guiLeft;
        int relY = mouseY - guiTop;

        for (GuiConfig.Element el : config.elements) {
            switch (el.type) {
                case TEXT_STATIC:
                    renderTextStatic(el);
                    break;
                case TEXT_DYNAMIC:
                    renderTextDynamic(el);
                    break;
                case TEXT_PROGRESS:
                    renderTextProgress(el);
                    break;
                case BUTTON:
                    // 在背景层已渲染，这里处理 tooltip
                    if (isHovered(el, relX, relY)) {
                        List<String> tooltip = new ArrayList<String>();
                        tooltip.add(tile.isRunning() 
                            ? I18n.format("gui.button.tooltip.stop") 
                            : I18n.format("gui.button.tooltip.start"));
                        drawCreativeTabHoveringText(tooltip.get(0), relX, relY);
                    }
                    break;
                default:
                    break;
            }
        }

        // 其他元素的 tooltip
        for (GuiConfig.Element el : config.elements) {
            if (!isHovered(el, relX, relY)) continue;

            List<String> tooltip = new ArrayList<String>();
            switch (el.type) {
                case ENERGY_BAR:
                    if (tile.getCurrentEnergyOutput() > 0) {
                        tooltip.add(String.format(I18n.format("gui.tooltip.energy.generating"), tile.getCurrentEnergyOutput()));
                    }
                    tooltip.add(String.format(I18n.format("gui.tooltip.energy.stored"), tile.getEnergyStored(), tile.getMaxEnergyStored()));
                    break;
                case PROGRESS_BAR:
                    if (tile.getMaxProgress() > 0) {
                        int pct = tile.getProgress() * 100 / tile.getMaxProgress();
                        tooltip.add(String.format(I18n.format("gui.tooltip.progress"), pct));
                    }
                    break;
                case STATUS_ICON:
                    tooltip.add(tile.isFormed() 
                        ? I18n.format("gui.tooltip.structure.formed") 
                        : I18n.format("gui.tooltip.structure.incomplete"));
                    break;
                default:
                    break;
            }
            if (!tooltip.isEmpty()) drawCreativeTabHoveringText(tooltip.get(0), relX, relY);
            break;
        }
    }

    // ── 渲染辅助 ──────────────────────────────────────────────────────────────

    private void renderEnergyBar(int gx, int gy, GuiConfig.Element el, int texOff, int bgX) {
        // 检查机器是否使用能量
        boolean hasEnergyUsage = tile.getMaxEnergyStored() > 0;
        
        if (!hasEnergyUsage) {
            // 不需要能量，不渲染
            return;
        }
        
        // 能量槽背景（纹理位置：(176,94)，大小由元素决定）
        drawTexturedModalRect(gx + el.x, gy + el.y, 176, 94, el.width, el.height);
        
        // 能量条填充（从下往上，纹理位置：(7,59)，大小 8×59）
        // 填充区域比槽小一点，需要居中
        int barW = 8, barH = 59;
        int barX = el.x + (el.width - barW) / 2;
        int barY = el.y + (el.height - barH) / 2;
        
        if (tile.getMaxEnergyStored() > 0) {
            int filled = (int) ((float) tile.getEnergyStored() / tile.getMaxEnergyStored() * barH);
            if (filled > 0) {
                drawTexturedModalRect(
                    gx + barX, gy + barY + barH - filled,
                    7, 59 + 59 - filled,
                    barW, filled);
            }
        }
    }

    private void renderProgressBar(int gx, int gy, GuiConfig.Element el, int texOff, int bgX) {
        // 进度条边框（纹理位置：(0,166)，大小由元素决定）
        drawTexturedModalRect(gx + el.x, gy + el.y, 0, 166, el.width, el.height);
        
        // 进度条填充（从左往右，纹理位置：(0,174)，大小由元素决定）
        if (tile.getMaxProgress() > 0 && tile.getProgress() > 0) {
            int filled = (int) ((float)(tile.getMaxProgress() - tile.getProgress())
                                / tile.getMaxProgress() * el.width);
            if (filled > 0) {
                drawTexturedModalRect(
                    gx + el.x, gy + el.y,
                    0, 174,
                    filled, el.height);
            }
        }
    }

    private void renderStatusIcon(int gx, int gy, GuiConfig.Element el, int bgX) {
        // 根据结构是否形成，选择不同的纹理
        // 未成型：(176,0)，大小 16x16
        // 已成型：(192,0)，大小 16x16
        int u = tile.isFormed() ? 192 : 176;
        drawTexturedModalRect(gx + el.x, gy + el.y, u, 0, el.width, el.height);
    }

    private void renderFluidTank(int gx, int gy, GuiConfig.Element el, int texOff, int bgX) {
        drawTexturedModalRect(gx + el.x, gy + el.y, bgX, texOff, el.width, el.height);
        // TODO: 当 TileMachineController 暴露流体信息到客户端后实现填充渲染
    }

    private void renderTextStatic(GuiConfig.Element el) {
        if (el.text.isEmpty()) return;
        // 判断是否是 l10n key
        String text = el.text.startsWith("gui.text.") ? I18n.format(el.text) : el.text;
        fontRendererObj.drawString(text, el.x, el.y, el.textColor);
    }

    private void renderTextDynamic(GuiConfig.Element el) {
        if (el.text.isEmpty()) return;
        // 动态替换文本中的占位符
        String text = el.text
            .replace("{energy}", String.valueOf(tile.getEnergyStored()))
            .replace("{maxEnergy}", String.valueOf(tile.getMaxEnergyStored()))
            .replace("{output}", String.valueOf(tile.getCurrentEnergyOutput()));
        // 判断是否包含 l10n key
        if (text.contains("gui.text.")) {
            // 提取并本地化 key
            for (String key : text.split(" ")) {
                if (key.startsWith("gui.text.")) {
                    text = text.replace(key, I18n.format(key));
                }
            }
        }
        fontRendererObj.drawString(text, el.x, el.y, el.textColor);
    }

    private void renderTextProgress(GuiConfig.Element el) {
        if (tile.getMaxProgress() <= 0) return;
        int pct = tile.getProgress() * 100 / tile.getMaxProgress();
        String text = el.text.isEmpty() ? (pct + "%") : el.text.replace("{progress}", String.valueOf(pct));
        fontRendererObj.drawString(text, el.x, el.y, el.textColor);
    }

    private void renderButton(int gx, int gy, GuiConfig.Element el) {
        // 简单的按钮渲染：根据运行状态显示不同文本
        // 使用 I18n 本地化按钮文本
        String btnText = tile.isRunning() 
            ? I18n.format(el.buttonTextStop) 
            : I18n.format(el.buttonTextStart);
        
        // 按钮背景（可以用纹理，这里先用简单的矩形）
        // TODO: 如果需要纹理按钮，可以在配置中添加纹理坐标
        int color = tile.isRunning() ? 0xFF5555 : 0x55FF55; // 红色停止，绿色启动
        drawRect(gx + el.x, gy + el.y, gx + el.x + el.width, gy + el.y + el.height, 0x80000000 | color);
        
        // 按钮文本
        int textWidth = fontRendererObj.getStringWidth(btnText);
        int textX = el.x + (el.width - textWidth) / 2;
        int textY = el.y + (el.height - fontRendererObj.FONT_HEIGHT) / 2;
        fontRendererObj.drawString(btnText, textX, textY, 0xFFFFFF);
    }

    private boolean isHovered(GuiConfig.Element el, int relX, int relY) {
        return relX >= el.x && relX < el.x + el.width
            && relY >= el.y && relY < el.y + el.height;
    }

    // ── 鼠标点击处理 ──────────────────────────────────────────────────────────
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        
        int relX = mouseX - guiLeft;
        int relY = mouseY - guiTop;

        for (GuiConfig.Element el : config.elements) {
            if (el.type == GuiConfig.ElementType.BUTTON && isHovered(el, relX, relY)) {
                // 发送网络包切换运行状态
                MultiBlocky.NETWORK.sendToServer(new PacketToggleMachine(tile.xCoord, tile.yCoord, tile.zCoord));
                break;
            }
        }
    }
}
