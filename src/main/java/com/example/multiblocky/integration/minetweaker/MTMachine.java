package com.example.multiblocky.integration.minetweaker;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.common.registry.RecipeRegistry;
import com.example.multiblocky.crafting.MachineRecipe;
import com.example.multiblocky.gui.GuiConfig;
import com.example.multiblocky.machine.MachineDefinition;
import com.example.multiblocky.machine.MachineDefinitionRegistry;
import com.example.multiblocky.structure.MachineStructure;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IItemStack;
import minetweaker.api.liquid.ILiquidStack;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.List;

/**
 * CraftTweaker / MineTweaker 集成。
 *
 * <h3>ZenScript 用法示例：</h3>
 * <pre>
 * import mods.multiblocky.Machine;
 * import mods.multiblocky.Recipe;
 *
 * // ① 定义机器结构（无 GUI / 无内置配方，完全由 CT 驱动）
 * Machine.define(
 *   "my_smelter",                         // machineId
 *   "My Smelter",                         // 显示名称
 *   3, 3, 3,                              // width, height, depth
 *   ["AAA","ACA","AAA",                   // pattern：每层用逗号分隔，层间用 "|" 分隔
 *    "AAA","A A","AAA",
 *    "AAA","AIA","AAA"],
 *   {                                     // blocks: {char -> "modid:block[:meta]"}
 *     "A": "multiblocky:machine_casing",
 *     "I": "multiblocky:item_input"
 *   }
 * );
 *
 * // ② 添加配方（普通耗能机器）
 * Recipe.add("my_smelter", "iron_from_ore", 200, 100, 0,
 *   [<minecraft:iron_ore>], [<minecraft:iron_ingot> * 2],
 *   null, null);
 *
 * // ③ 添加发电机配方（能量产出 > 0）
 * Recipe.add("my_generator", "coal_gen", 1600, 0, 80,
 *   [<minecraft:coal>], null, null, null);
 *
 * // ④ 移除配方
 * Recipe.remove("my_smelter", "iron_from_ore");
 * </pre>
 */
@ZenClass("mods.multiblocky.Machine")
public class MTMachine {

    /**
     * 在运行时定义（或覆盖）一台机器。
     *
     * @param machineId  唯一 ID
     * @param name       显示名称
     * @param width      结构宽度
     * @param height     结构高度
     * @param depth      结构深度
     * @param patternRows pattern 行（按 Y 从下到上、Z 从前到后排列，例如 3×3×3 共 9 行）
     * @param blockDefs  字符映射，格式 "C"="modid:block" 或 "C"="modid:block:meta"
     */
    @ZenMethod
    public static void define(String machineId, String name,
                               int width, int height, int depth,
                               String[] patternRows,
                               java.util.Map<String, String> blockDefs) {
        MineTweakerAPI.apply(new DefineMachineAction(
            machineId, name, width, height, depth, patternRows, blockDefs));
    }

    // ── 内部 Action ───────────────────────────────────────────────────────────

    private static class DefineMachineAction implements IUndoableAction {
        private final String machineId, name;
        private final int width, height, depth;
        private final String[] patternRows;
        private final java.util.Map<String, String> blockDefs;
        private MachineDefinition previous;

        DefineMachineAction(String machineId, String name,
                            int w, int h, int d,
                            String[] patternRows,
                            java.util.Map<String, String> blockDefs) {
            this.machineId  = machineId;
            this.name       = name;
            this.width      = w; this.height = h; this.depth = d;
            this.patternRows = patternRows;
            this.blockDefs  = blockDefs;
        }

        @Override
        public void apply() {
            previous = MachineDefinitionRegistry.get(machineId);

            // 构建 JSON 对象，复用 MachineDefinitionRegistry.parse()
            JsonObject root = new JsonObject();
            root.addProperty("id",   machineId);
            root.addProperty("name", name);

            JsonObject size = new JsonObject();
            size.addProperty("width",  width);
            size.addProperty("height", height);
            size.addProperty("depth",  depth);
            root.add("size", size);

            // blocks
            if (blockDefs != null && !blockDefs.isEmpty()) {
                JsonObject blocks = new JsonObject();
                for (java.util.Map.Entry<String, String> e : blockDefs.entrySet()) {
                    String val = e.getValue();
                    String[] parts = val.split(":");
                    JsonObject bi = new JsonObject();
                    if (parts.length >= 3) {
                        // modid:name:meta
                        bi.addProperty("block", parts[0] + ":" + parts[1]);
                        try { bi.addProperty("meta", Integer.parseInt(parts[2])); }
                        catch (NumberFormatException ignored) {}
                    } else {
                        bi.addProperty("block", val);
                    }
                    blocks.add(e.getKey(), bi);
                }
                root.add("blocks", blocks);
            }

            // pattern: 把 patternRows 按 height 分层
            JsonArray layers = new JsonArray();
            int rowsPerLayer = depth; // 每层 depth 行
            for (int y = 0; y < height; y++) {
                JsonArray layer = new JsonArray();
                for (int z = 0; z < rowsPerLayer; z++) {
                    int idx = y * rowsPerLayer + z;
                    layer.add(new com.google.gson.JsonPrimitive(
                        idx < patternRows.length ? patternRows[idx] : ""));
                }
                layers.add(layer);
            }
            root.add("pattern", layers);

            MachineDefinition def = MachineDefinitionRegistry.parse(root);
            MachineDefinitionRegistry.register(def);
        }

        @Override public boolean canUndo()      { return true; }
        @Override public void undo() {
            if (previous != null) MachineDefinitionRegistry.register(previous);
        }
        @Override public String describe()      { return "Defining MultiBlocky machine: " + machineId; }
        @Override public String describeUndo()  { return "Removing MultiBlocky machine: " + machineId; }
        @Override public Object getOverrideKey(){ return null; }
    }
}
