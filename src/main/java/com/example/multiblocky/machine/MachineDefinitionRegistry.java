package com.example.multiblocky.machine;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.crafting.MachineRecipe;
import com.example.multiblocky.gui.GuiConfig;
import com.example.multiblocky.structure.MachineStructure;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 机器定义注册表。
 *
 * <p>在 preInit 阶段扫描 {@code config/multiblocky/machines/} 目录，
 * 每个 JSON 文件定义一种机器（结构 + GUI 布局 + 内置配方）。</p>
 *
 * <h3>JSON 文件格式示例：</h3>
 * <pre>
 * {
 *   "id": "my_generator",
 *   "name": "My Generator",
 *   "size": { "width":3, "height":3, "depth":3 },
 *   "blocks": {
 *     "A": { "block": "multiblocky:machine_casing" }
 *   },
 *   "pattern": [
 *     ["AAA","ACA","AAA"],
 *     ["AAA","A A","AAA"],
 *     ["AGA","AGA","AGA"]
 *   ],
 *   "gui": {
 *     "width": 176, "height": 166,
 *     "texture": "multiblocky:textures/gui/machine_controller.png",
 *     "elements": [
 *       { "type": "energy_bar",   "x": 8,  "y": 16, "width": 16, "height": 54 },
 *       { "type": "progress_bar", "x": 79, "y": 34, "width": 24, "height": 17 },
 *       { "type": "status_icon",  "x": 8,  "y": 75, "width": 16, "height": 16 },
 *       { "type": "player_inventory", "x": 8, "y": 84, "width": 162, "height": 76 }
 *     ]
 *   },
 *   "recipes": [
 *     {
 *       "id": "coal_gen",
 *       "duration": 200,
 *       "energy_per_tick": 0,
 *       "energy_output": 80,
 *       "item_inputs":  [ { "item": "minecraft:coal", "meta": 0, "count": 1 } ],
 *       "item_outputs": [],
 *       "fluid_inputs":  [],
 *       "fluid_outputs": []
 *     }
 *   ]
 * }
 * </pre>
 */
public class MachineDefinitionRegistry {

    private static final Map<String, MachineDefinition> DEFINITIONS = new HashMap<String, MachineDefinition>();

    // ── 加载入口 ─────────────────────────────────────────────────────────────

    public static void load(File configDir) {
        File dir = new File(configDir, MultiBlocky.MODID + "/machines");
        if (!dir.exists()) {
            dir.mkdirs();
            writeExamples(dir);
        }

        File[] files = dir.listFiles();
        if (files == null) return;

        for (File f : files) {
            if (!f.getName().endsWith(".json")) continue;
            try {
                JsonObject root = new JsonParser().parse(new FileReader(f)).getAsJsonObject();
                MachineDefinition def = parse(root);
                DEFINITIONS.put(def.getId(), def);
                MultiBlocky.logger.info("[MultiBlocky] Loaded machine: " + def.getId());
            } catch (Exception e) {
                MultiBlocky.logger.error("[MultiBlocky] Failed to load machine from " + f.getName(), e);
            }
        }
    }

    // ── API ───────────────────────────────────────────────────────────────────

    public static void register(MachineDefinition def) {
        DEFINITIONS.put(def.getId(), def);
    }

    public static MachineDefinition get(String id) {
        return DEFINITIONS.get(id);
    }

    public static Map<String, MachineDefinition> getAll() {
        return new HashMap<String, MachineDefinition>(DEFINITIONS);
    }

    // ── JSON 解析 ─────────────────────────────────────────────────────────────

    public static MachineDefinition parse(JsonObject root) {
        String id   = root.get("id").getAsString();
        String name = root.has("name") ? root.get("name").getAsString() : id;

        MachineStructure structure = MachineStructure.fromJson(root);

        GuiConfig guiConfig = root.has("gui")
            ? GuiConfig.fromJson(root, MultiBlocky.MODID)
            : GuiConfig.createDefault(MultiBlocky.MODID);

        List<MachineRecipe> recipes = new ArrayList<MachineRecipe>();
        if (root.has("recipes")) {
            for (JsonElement re : root.getAsJsonArray("recipes")) {
                recipes.add(parseRecipe(re.getAsJsonObject(), id));
            }
        }

        // 解析催化剂（可选）
        ItemStack catalyst = null;
        if (root.has("catalyst")) {
            catalyst = parseItemStack(root.getAsJsonObject("catalyst"));
        }

        return new MachineDefinition(id, name, structure, guiConfig, recipes, catalyst);
    }

    // ── 配方解析 ─────────────────────────────────────────────────────────────

    public static MachineRecipe parseRecipe(JsonObject obj, String machineId) {
        String rid        = obj.has("id") ? obj.get("id").getAsString() : java.util.UUID.randomUUID().toString();
        int    duration   = obj.has("duration")       ? obj.get("duration").getAsInt()       : 200;
        int    ept        = obj.has("energy_per_tick") ? obj.get("energy_per_tick").getAsInt() : 0;
        int    eout       = obj.has("energy_output")   ? obj.get("energy_output").getAsInt()   : 0;

        MachineRecipe recipe = new MachineRecipe(rid, machineId, duration, ept, eout);

        if (obj.has("item_inputs")) {
            for (JsonElement e : obj.getAsJsonArray("item_inputs")) {
                ItemStack s = parseItemStack(e.getAsJsonObject());
                if (s != null) recipe.addItemInput(s);
            }
        }
        if (obj.has("item_outputs")) {
            for (JsonElement e : obj.getAsJsonArray("item_outputs")) {
                ItemStack s = parseItemStack(e.getAsJsonObject());
                if (s != null) recipe.addItemOutput(s);
            }
        }
        if (obj.has("fluid_inputs")) {
            for (JsonElement e : obj.getAsJsonArray("fluid_inputs")) {
                FluidStack s = parseFluidStack(e.getAsJsonObject());
                if (s != null) recipe.addFluidInput(s);
            }
        }
        if (obj.has("fluid_outputs")) {
            for (JsonElement e : obj.getAsJsonArray("fluid_outputs")) {
                FluidStack s = parseFluidStack(e.getAsJsonObject());
                if (s != null) recipe.addFluidOutput(s);
            }
        }
        return recipe;
    }

    // ── 物品 / 流体解析辅助 ───────────────────────────────────────────────────

    @SuppressWarnings("deprecation")
    private static ItemStack parseItemStack(JsonObject obj) {
        if (!obj.has("item")) return null;
        String itemName = obj.get("item").getAsString();
        int    meta     = obj.has("meta")  ? obj.get("meta").getAsInt()  : 0;
        int    count    = obj.has("count") ? obj.get("count").getAsInt() : 1;

        Item item = (Item) Item.itemRegistry.getObject(itemName);
        if (item == null) {
            MultiBlocky.logger.warn("[MultiBlocky] Unknown item: " + itemName);
            return null;
        }
        return new ItemStack(item, count, meta);
    }

    private static FluidStack parseFluidStack(JsonObject obj) {
        if (!obj.has("fluid")) return null;
        String fluidName = obj.get("fluid").getAsString();
        int    amount    = obj.has("amount") ? obj.get("amount").getAsInt() : 1000;

        Fluid fluid = FluidRegistry.getFluid(fluidName);
        if (fluid == null) {
            MultiBlocky.logger.warn("[MultiBlocky] Unknown fluid: " + fluidName);
            return null;
        }
        return new FluidStack(fluid, amount);
    }

    // ── 默认示例生成 ──────────────────────────────────────────────────────────

    private static void writeExamples(File dir) {
        // 示例1：煤炭发电机
        String generator =
            "{\n" +
            "  \"id\": \"example_generator\",\n" +
            "  \"name\": \"Example Generator\",\n" +
            "  \"size\": { \"width\": 3, \"height\": 3, \"depth\": 3 },\n" +
            "  \"blocks\": {\n" +
            "    \"A\": { \"block\": \"multiblocky:machine_casing\" }\n" +
            "  },\n" +
            "  \"pattern\": [\n" +
            "    [\"AAA\", \"ACA\", \"AAA\"],\n" +
            "    [\"AIA\", \"A A\", \"AAA\"],\n" +
            "    [\"AGA\", \"AGA\", \"AGA\"]\n" +
            "  ],\n" +
            "  \"catalyst\": { \"item\": \"minecraft:diamond\", \"count\": 1 },\n" +
            "  \"gui\": {\n" +
            "    \"width\": 176, \"height\": 166,\n" +
            "    \"texture\": \"multiblocky:textures/gui/machine_controller.png\",\n" +
            "    \"elements\": [\n" +
            "      { \"type\": \"text_static\",      \"x\": 60, \"y\": 6,  \"text\": \"gui.text.generator\", \"textColor\": \"#404040\" },\n" +
            "      { \"type\": \"energy_bar\",        \"x\": 8,  \"y\": 16, \"width\": 16, \"height\": 54 },\n" +
            "      { \"type\": \"text_dynamic\",      \"x\": 30, \"y\": 20, \"text\": \"{energy}/{maxEnergy} \" + \"gui.text.energy_unit\", \"textColor\": \"#00AA00\" },\n" +
            "      { \"type\": \"progress_bar\",      \"x\": 79, \"y\": 34, \"width\": 24, \"height\": 17 },\n" +
            "      { \"type\": \"text_progress\",     \"x\": 110, \"y\": 36, \"text\": \"{progress}%\", \"textColor\": \"#0000AA\" },\n" +
            "      { \"type\": \"status_icon\",       \"x\": 8,  \"y\": 75, \"width\": 16, \"height\": 16 },\n" +
            "      { \"type\": \"player_inventory\",  \"x\": 8,  \"y\": 84, \"width\": 162, \"height\": 76 }\n" +
            "    ]\n" +
            "  },\n" +
            "  \"recipes\": [\n" +
            "    {\n" +
            "      \"id\": \"coal\",\n" +
            "      \"duration\": 1600,\n" +
            "      \"energy_per_tick\": 0,\n" +
            "      \"energy_output\": 80,\n" +
            "      \"item_inputs\":  [ { \"item\": \"minecraft:coal\", \"meta\": 0, \"count\": 1 } ],\n" +
            "      \"item_outputs\": [],\n" +
            "      \"fluid_inputs\":  [],\n" +
            "      \"fluid_outputs\": []\n" +
            "    }\n" +
            "  ]\n" +
            "}\n";

        // 示例2：合成机器
        String crafter =
            "{\n" +
            "  \"id\": \"example_crafter\",\n" +
            "  \"name\": \"Example Crafter\",\n" +
            "  \"size\": { \"width\": 3, \"height\": 3, \"depth\": 3 },\n" +
            "  \"blocks\": {\n" +
            "    \"A\": { \"block\": \"multiblocky:machine_casing\" }\n" +
            "  },\n" +
            "  \"pattern\": [\n" +
            "    [\"AIA\", \"ACA\", \"AOA\"],\n" +
            "    [\"AEA\", \"A A\", \"AEA\"],\n" +
            "    [\"AAA\", \"AAA\", \"AAA\"]\n" +
            "  ],\n" +
            "  \"gui\": {\n" +
            "    \"width\": 176, \"height\": 166,\n" +
            "    \"texture\": \"multiblocky:textures/gui/machine_controller.png\",\n" +
            "    \"elements\": [\n" +
            "      { \"type\": \"text_static\",      \"x\": 60, \"y\": 6,  \"text\": \"Crafter\", \"textColor\": \"#404040\" },\n" +
            "      { \"type\": \"energy_bar\",        \"x\": 8,  \"y\": 16, \"width\": 16, \"height\": 54 },\n" +
            "      { \"type\": \"progress_bar\",      \"x\": 79, \"y\": 34, \"width\": 24, \"height\": 17 },\n" +
            "      { \"type\": \"text_progress\",     \"x\": 110, \"y\": 36, \"text\": \"{progress}%\", \"textColor\": \"#0000AA\" },\n" +
            "      { \"type\": \"status_icon\",       \"x\": 8,  \"y\": 75, \"width\": 16, \"height\": 16 },\n" +
            "      { \"type\": \"player_inventory\",  \"x\": 8,  \"y\": 84, \"width\": 162, \"height\": 76 }\n" +
            "    ]\n" +
            "  },\n" +
            "  \"recipes\": []\n" +
            "}\n";

        try {
            writeFile(new File(dir, "example_generator.json"), generator);
            writeFile(new File(dir, "example_crafter.json"), crafter);
        } catch (Exception e) {
            MultiBlocky.logger.error("[MultiBlocky] Failed to write example machines", e);
        }
    }

    private static void writeFile(File f, String content) throws Exception {
        java.io.FileWriter fw = new java.io.FileWriter(f);
        fw.write(content);
        fw.close();
    }
}
