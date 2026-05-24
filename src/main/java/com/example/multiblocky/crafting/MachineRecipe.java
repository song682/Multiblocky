package com.example.multiblocky.crafting;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 多方块机器配方。
 *
 * <p>energyPerTick > 0 且 energyOutput == 0 → 耗能配方（普通机器）<br>
 * energyOutput > 0 且 energyPerTick == 0 → 产能配方（发电机）
 * 两者同时为 0 → 纯物品/流体转化（时间驱动）。</p>
 */
public class MachineRecipe {

    private final String recipeId;
    private final String machineId;
    private final int duration;       // 配方总 tick 数
    private final int energyPerTick;  // 每 tick 消耗能量（机器用）
    private final int energyOutput;   // 每 tick 产出能量（发电机用）

    private final List<ItemStack> itemInputs    = new ArrayList<ItemStack>();
    private final List<ItemStack> itemOutputs   = new ArrayList<ItemStack>();
    private final List<FluidStack> fluidInputs  = new ArrayList<FluidStack>();
    private final List<FluidStack> fluidOutputs = new ArrayList<FluidStack>();

    public MachineRecipe(String recipeId, String machineId, int duration, int energyPerTick) {
        this(recipeId, machineId, duration, energyPerTick, 0);
    }

    public MachineRecipe(String recipeId, String machineId, int duration, int energyPerTick, int energyOutput) {
        this.recipeId     = recipeId;
        this.machineId    = machineId;
        this.duration     = duration;
        this.energyPerTick = energyPerTick;
        this.energyOutput  = energyOutput;
    }

    // ─── 配料 ────────────────────────────────────────────────────────────────
    public void addItemInput(ItemStack input)     { if (input  != null) itemInputs.add(input); }
    public void addItemOutput(ItemStack output)   { if (output != null) itemOutputs.add(output); }
    public void addFluidInput(FluidStack input)   { if (input  != null) fluidInputs.add(input); }
    public void addFluidOutput(FluidStack output) { if (output != null) fluidOutputs.add(output); }

    // ─── 匹配辅助 ─────────────────────────────────────────────────────────────
    /** 检查目标物品是否满足该槽位的输入需求（忽略 NBT）。 */
    public static boolean itemMatches(ItemStack required, ItemStack actual) {
        if (required == null) return true;
        if (actual   == null || actual.stackSize < required.stackSize) return false;
        return required.getItem() == actual.getItem()
            && required.getItemDamage() == actual.getItemDamage();
    }

    /** 是否为产能配方（发电机）。 */
    public boolean isGenerator() { return energyOutput > 0; }

    // ─── Getter ───────────────────────────────────────────────────────────────
    public String getRecipeId()          { return recipeId; }
    public String getMachineId()         { return machineId; }
    public int getDuration()             { return duration; }
    public int getEnergyPerTick()        { return energyPerTick; }
    public int getEnergyOutput()         { return energyOutput; }
    public List<ItemStack>  getItemInputs()    { return itemInputs; }
    public List<ItemStack>  getItemOutputs()   { return itemOutputs; }
    public List<FluidStack> getFluidInputs()   { return fluidInputs; }
    public List<FluidStack> getFluidOutputs()  { return fluidOutputs; }
}
