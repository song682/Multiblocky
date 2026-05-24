package com.example.multiblocky.structure;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/**
 * 多方块结构定义。
 *
 * <h3>特殊 pattern 字符（不在 blocks 映射中）：</h3>
 * <pre>
 *   ' '  – 任意方块（不检查）
 *   'C'  – 控制器位置（占位，跳过检查）
 *   'I'  – 物品输入口  (multiblocky:item_input)
 *   'O'  – 物品输出口  (multiblocky:item_output)
 *   'i'  – 流体输入口  (multiblocky:fluid_input)
 *   'o'  – 流体输出口  (multiblocky:fluid_output)
 *   'E'  – 能量输入口  (multiblocky:energy_input)
 *   'G'  – 能量输出口  (multiblocky:energy_output)
 * </pre>
 * 用户也可在 blocks 段自定义映射，自定义优先。
 */
public class MachineStructure {

    // ── 内置特殊字符到 modid:name 的映射 ───────────────────────────────────
    private static final Map<Character, String> SPECIAL = new HashMap<Character, String>();
    static {
        SPECIAL.put('I', "multiblocky:item_input");
        SPECIAL.put('O', "multiblocky:item_output");
        SPECIAL.put('i', "multiblocky:fluid_input");
        SPECIAL.put('o', "multiblocky:fluid_output");
        SPECIAL.put('E', "multiblocky:energy_input");
        SPECIAL.put('G', "multiblocky:energy_output");
    }

    private String id;
    private String name;
    private int width, height, depth;
    // 控制器在 pattern 中的相对偏移（由解析时确定）
    private int controllerOffsetX, controllerOffsetY, controllerOffsetZ;

    /** 用户自定义字符映射（覆盖 SPECIAL） */
    private final Map<Character, BlockInfo> blockMap = new HashMap<Character, BlockInfo>();
    private char[][][] pattern;

    // ── 工厂方法 ─────────────────────────────────────────────────────────────

    public static MachineStructure fromJson(JsonObject json) {
        MachineStructure s = new MachineStructure();
        s.id   = json.get("id").getAsString();
        s.name = json.has("name") ? json.get("name").getAsString() : s.id;

        JsonObject size = json.getAsJsonObject("size");
        s.width  = size.get("width").getAsInt();
        s.height = size.get("height").getAsInt();
        s.depth  = size.get("depth").getAsInt();

        // 用户自定义方块映射（可覆盖特殊字符）
        if (json.has("blocks")) {
            JsonObject blocks = json.getAsJsonObject("blocks");
            for (Map.Entry<String, com.google.gson.JsonElement> entry : blocks.entrySet()) {
                char key = entry.getKey().charAt(0);
                JsonObject bi = entry.getValue().getAsJsonObject();
                String blockName = bi.get("block").getAsString();
                int meta = bi.has("meta") ? bi.get("meta").getAsInt() : 0;
                s.blockMap.put(key, new BlockInfo(blockName, meta));
            }
        }

        s.pattern = new char[s.height][s.depth][s.width];
        JsonArray layers = json.getAsJsonArray("pattern");
        for (int y = 0; y < s.height && y < layers.size(); y++) {
            JsonArray layer = layers.get(y).getAsJsonArray();
            for (int z = 0; z < s.depth && z < layer.size(); z++) {
                String row = layer.get(z).getAsString();
                for (int x = 0; x < s.width && x < row.length(); x++) {
                    char c = row.charAt(x);
                    s.pattern[y][z][x] = c;
                    if (c == 'C') {
                        s.controllerOffsetX = x;
                        s.controllerOffsetY = y;
                        s.controllerOffsetZ = z;
                    }
                }
            }
        }
        return s;
    }

    // ── 结构检查 ─────────────────────────────────────────────────────────────

    /**
     * 检查多方块结构是否完整。
     * 控制器坐标 (cx, cy, cz) 由外部传入，facing 为控制器朝向元数据（0=南,1=西,2=北,3=东）。
     */
    public boolean checkStructure(World world, int cx, int cy, int cz, int facing) {
        // 将控制器格子旋转后放回世界坐标，得到 pattern[0][0][0] 的世界起点
        int[] rotatedCtrl = rotateCoords(controllerOffsetX, controllerOffsetY, controllerOffsetZ,
                                         width, depth, facing);
        int startX = cx - rotatedCtrl[0];
        int startY = cy - rotatedCtrl[1];
        int startZ = cz - rotatedCtrl[2];

        for (int py = 0; py < height; py++) {
            for (int pz = 0; pz < depth; pz++) {
                for (int px = 0; px < width; px++) {
                    char key = pattern[py][pz][px];
                    if (key == ' ' || key == 'C') continue;

                    BlockInfo required = resolveBlock(key);
                    if (required == null) continue; // 未知字符，跳过

                    int[] rc = rotateCoords(px, py, pz, width, depth, facing);
                    int wx = startX + rc[0];
                    int wy = startY + rc[1];
                    int wz = startZ + rc[2];

                    Block block = world.getBlock(wx, wy, wz);
                    if (block == null) return false;

                    String actualName = Block.blockRegistry.getNameForObject(block);
                    int actualMeta   = world.getBlockMetadata(wx, wy, wz);

                    // energy_output 允许任意 meta（因为 meta 表示等级）
                    boolean metaOk = required.meta < 0
                                  || required.blockName.contains("energy_output")
                                  || actualMeta == required.meta;

                    if (!actualName.equals(required.blockName) || !metaOk) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** 解析字符到 BlockInfo：先查用户映射，再查特殊映射。 */
    private BlockInfo resolveBlock(char key) {
        if (blockMap.containsKey(key)) return blockMap.get(key);
        if (SPECIAL.containsKey(key))  return new BlockInfo(SPECIAL.get(key), -1 /* 忽略 meta */);
        return null;
    }

    // ── 坐标旋转 ─────────────────────────────────────────────────────────────

    /**
     * 根据朝向旋转 pattern 局部坐标 -> 旋转后坐标。
     * facing: 0=南(+Z), 1=西(-X), 2=北(-Z), 3=东(+X)
     */
    private static int[] rotateCoords(int x, int y, int z, int w, int d, int facing) {
        switch (facing) {
            case 1: return new int[]{d - 1 - z, y, x};
            case 2: return new int[]{w - 1 - x, y, d - 1 - z};
            case 3: return new int[]{z, y, w - 1 - x};
            default: return new int[]{x, y, z};
        }
    }

    // ── Getter ───────────────────────────────────────────────────────────────
    public String getId()   { return id; }
    public String getName() { return name; }
    public int getWidth()   { return width; }
    public int getHeight()  { return height; }
    public int getDepth()   { return depth; }

    // ── 内部类 ────────────────────────────────────────────────────────────────
    public static class BlockInfo {
        public final String blockName;
        /** meta < 0 表示忽略检查 */
        public final int meta;

        public BlockInfo(String blockName, int meta) {
            this.blockName = blockName;
            this.meta = meta;
        }
    }
}
