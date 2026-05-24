package com.example.multiblocky.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * GUI 配置 - 从 JSON 解析，支持用户自定义面板布局。
 *
 * <h3>支持的元素类型：</h3>
 * <pre>
 *   energy_bar       - 能量条（从下往上填充）
 *   progress_bar     - 进度条（从左往右填充）
 *   status_icon      - 结构形成状态图标
 *   fluid_tank       - 流体槽显示（从下往上填充）
 *   item_slot        - 物品格，需要额外的 input: true/false 字段
 *   player_inventory - 玩家背包（固定渲染在底部）
 * </pre>
 *
 * <h3>纹理布局约定（默认 256×256）：</h3>
 * <pre>
 *   [0, 0]              – GUI 背景，尺寸 width × height
 *   [width, 0]          – 动态元素背景图（按元素顺序垂直排列，每段 el.height 像素高）
 *   [width + el.width, ...] – 对应填充图
 *   [width + 32, 0]     – 状态图标（formed），紧接 [width + 32 + el.width, 0] – 未形成
 * </pre>
 */
public class GuiConfig {

    public final ResourceLocation texture;
    public final int width;
    public final int height;
    public final List<Element> elements;

    public GuiConfig(ResourceLocation texture, int width, int height, List<Element> elements) {
        this.texture  = texture;
        this.width    = width;
        this.height   = height;
        this.elements = elements;
    }

    // ── 默认配置 ──────────────────────────────────────────────────────────────
    public static GuiConfig createDefault(String modid) {
        List<Element> els = new ArrayList<Element>();
        els.add(new Element(ElementType.ENERGY_BAR,        7,   14, 10, 61, false));  // 匹配 TUI 纹理尺寸
        els.add(new Element(ElementType.PROGRESS_BAR,      24,  15, 137, 8, false));  // 匹配 TUI 纹理尺寸
        els.add(new Element(ElementType.STATUS_ICON,       105, 38, 16, 16, false));  // 匹配 TUI 纹理尺寸
        els.add(new Element(ElementType.PLAYER_INVENTORY,  8,   84, 162, 76, false));
        return new GuiConfig(
            new ResourceLocation(modid, "textures/gui/machine_controller.png"),
            176, 166, els);
    }

    // ── JSON 解析 ─────────────────────────────────────────────────────────────
    public static GuiConfig fromJson(JsonObject root, String modid) {
        JsonObject gui = root.getAsJsonObject("gui");

        String texPath = gui.has("texture")
            ? gui.get("texture").getAsString()
            : modid + ":textures/gui/machine_controller.png";

        int w = gui.has("width")  ? gui.get("width").getAsInt()  : 176;
        int h = gui.has("height") ? gui.get("height").getAsInt() : 166;

        List<Element> elements = new ArrayList<Element>();
        if (gui.has("elements")) {
            for (JsonElement je : gui.getAsJsonArray("elements")) {
                JsonObject obj = je.getAsJsonObject();
                String typeStr = obj.get("type").getAsString().toUpperCase();
                ElementType type = ElementType.valueOf(typeStr);
                int x    = obj.has("x")      ? obj.get("x").getAsInt()      : 0;
                int y    = obj.has("y")      ? obj.get("y").getAsInt()      : 0;
                int ew   = obj.has("width")  ? obj.get("width").getAsInt()  : 16;
                int eh   = obj.has("height") ? obj.get("height").getAsInt() : 16;
                boolean isInput = !obj.has("input") || obj.get("input").getAsBoolean();
                
                // 文本相关字段
                String text = obj.has("text") ? obj.get("text").getAsString() : "";
                int textColor = obj.has("textColor") ? parseIntColor(obj.get("textColor").getAsString()) : 0x404040;
                
                // 按钮相关字段
                String btnStart = obj.has("textStart") ? obj.get("textStart").getAsString() : "gui.button.start";
                String btnStop = obj.has("textStop") ? obj.get("textStop").getAsString() : "gui.button.stop";
                
                elements.add(new Element(type, x, y, ew, eh, isInput, text, textColor, btnStart, btnStop));
            }
        }

        return new GuiConfig(parseTexture(texPath), w, h, elements);
    }

    private static ResourceLocation parseTexture(String path) {
        if (path.contains(":")) {
            String[] p = path.split(":", 2);
            return new ResourceLocation(p[0], p[1]);
        }
        return new ResourceLocation(path);
    }

    /** 解析颜色字符串，支持 #RRGGBB 或 0xRRGGBB 格式 */
    private static int parseIntColor(String colorStr) {
        if (colorStr.startsWith("#")) {
            return (int) Long.parseLong(colorStr.substring(1), 16);
        } else if (colorStr.startsWith("0x") || colorStr.startsWith("0X")) {
            return (int) Long.parseLong(colorStr.substring(2), 16);
        }
        return 0x404040;
    }

    // ── 类型枚举 ──────────────────────────────────────────────────────────────
    public enum ElementType {
        ENERGY_BAR,
        PROGRESS_BAR,
        STATUS_ICON,
        FLUID_TANK,
        ITEM_SLOT,
        PLAYER_INVENTORY,
        // 新增文本类型
        TEXT_STATIC,    // 静态文本（标题等）
        TEXT_DYNAMIC,   // 动态文本（显示能量、流体等信息）
        TEXT_PROGRESS,  // 进度文本（百分比）
        BUTTON          // 按钮（启动/停止）
    }

    // ── 元素描述 ──────────────────────────────────────────────────────────────
    public static class Element {
        public final ElementType type;
        public final int x, y, width, height;
        /** 仅对 ITEM_SLOT 有意义：是否为输入槽 */
        public final boolean isInput;
        /** 文本内容（仅 TEXT_* 类型使用） */
        public final String text;
        /** 文本颜色（仅 TEXT_* 类型使用，默认 0x404040） */
        public final int textColor;
        /** 按钮状态文本（仅 BUTTON 类型使用，支持 l10n key） */
        public final String buttonTextStart;
        public final String buttonTextStop;

        public Element(ElementType type, int x, int y, int width, int height, boolean isInput) {
            this(type, x, y, width, height, isInput, "", 0x404040, "gui.button.start", "gui.button.stop");
        }

        public Element(ElementType type, int x, int y, int width, int height, boolean isInput,
                      String text, int textColor, String btnStart, String btnStop) {
            this.type           = type;
            this.x              = x;
            this.y              = y;
            this.width          = width;
            this.height         = height;
            this.isInput        = isInput;
            this.text           = text;
            this.textColor      = textColor;
            this.buttonTextStart = btnStart;
            this.buttonTextStop  = btnStop;
        }
    }
}
