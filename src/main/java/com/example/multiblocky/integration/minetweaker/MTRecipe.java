package com.example.multiblocky.integration.minetweaker;

import com.example.multiblocky.common.registry.RecipeRegistry;
import com.example.multiblocky.crafting.MachineRecipe;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IItemStack;
import minetweaker.api.liquid.ILiquidStack;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

/**
 * CraftTweaker 配方 API。
 *
 * <pre>
 * import mods.multiblocky.Recipe;
 *
 * // 普通机器：耗能 100 RF/t，200 tick
 * Recipe.add("my_smelter", "smelt_iron", 200, 100, 0,
 *   [<minecraft:iron_ore>], [<minecraft:iron_ingot> * 2],
 *   null, null);
 *
 * // 发电机：产出 80 RF/t，1600 tick
 * Recipe.add("my_generator", "coal_gen", 1600, 0, 80,
 *   [<minecraft:coal>], null, null, null);
 *
 * // 移除配方
 * Recipe.remove("my_smelter", "smelt_iron");
 * </pre>
 */
@ZenClass("mods.multiblocky.Recipe")
public class MTRecipe {

    /**
     * 添加配方。
     *
     * @param machineId      目标机器 ID
     * @param recipeId       配方唯一 ID
     * @param duration       持续 tick 数
     * @param energyPerTick  每 tick 消耗能量（普通机器）
     * @param energyOutput   每 tick 产出能量（发电机；与 energyPerTick 互斥）
     * @param inputs         物品输入（可为 null）
     * @param outputs        物品输出（可为 null）
     * @param fluidInputs    流体输入（可为 null）
     * @param fluidOutputs   流体输出（可为 null）
     */
    @ZenMethod
    public static void add(String machineId, String recipeId,
                            int duration, int energyPerTick, int energyOutput,
                            IItemStack[] inputs, IItemStack[] outputs,
                            ILiquidStack[] fluidInputs, ILiquidStack[] fluidOutputs) {
        MineTweakerAPI.apply(new AddRecipeAction(
            machineId, recipeId, duration, energyPerTick, energyOutput,
            inputs, outputs, fluidInputs, fluidOutputs));
    }

    @ZenMethod
    public static void remove(String machineId, String recipeId) {
        MineTweakerAPI.apply(new RemoveRecipeAction(machineId, recipeId));
    }

    // ── AddRecipeAction ───────────────────────────────────────────────────────

    private static class AddRecipeAction implements IUndoableAction {
        private final String machineId, recipeId;
        private final int duration, energyPerTick, energyOutput;
        private final IItemStack[] inputs, outputs;
        private final ILiquidStack[] fluidInputs, fluidOutputs;
        private MachineRecipe added;

        AddRecipeAction(String machineId, String recipeId,
                        int duration, int energyPerTick, int energyOutput,
                        IItemStack[] inputs, IItemStack[] outputs,
                        ILiquidStack[] fluidInputs, ILiquidStack[] fluidOutputs) {
            this.machineId     = machineId;
            this.recipeId      = recipeId;
            this.duration      = duration;
            this.energyPerTick = energyPerTick;
            this.energyOutput  = energyOutput;
            this.inputs        = inputs;
            this.outputs       = outputs;
            this.fluidInputs   = fluidInputs;
            this.fluidOutputs  = fluidOutputs;
        }

        @Override
        public void apply() {
            added = new MachineRecipe(recipeId, machineId, duration, energyPerTick, energyOutput);
            if (inputs != null)      for (IItemStack  s : inputs)       added.addItemInput(toItem(s));
            if (outputs != null)     for (IItemStack  s : outputs)      added.addItemOutput(toItem(s));
            if (fluidInputs != null) for (ILiquidStack s : fluidInputs) added.addFluidInput(toFluid(s));
            if (fluidOutputs != null)for (ILiquidStack s : fluidOutputs)added.addFluidOutput(toFluid(s));
            RecipeRegistry.registerRecipe(added);
        }

        @Override public boolean canUndo()     { return true; }
        @Override public void undo()           { if (added != null) RecipeRegistry.removeRecipe(machineId, recipeId); }
        @Override public String describe()     { return "Adding MultiBlocky recipe " + recipeId + " for " + machineId; }
        @Override public String describeUndo() { return "Removing MultiBlocky recipe " + recipeId + " for " + machineId; }
        @Override public Object getOverrideKey(){ return null; }
    }

    // ── RemoveRecipeAction ────────────────────────────────────────────────────

    private static class RemoveRecipeAction implements IUndoableAction {
        private final String machineId, recipeId;

        RemoveRecipeAction(String machineId, String recipeId) {
            this.machineId = machineId;
            this.recipeId  = recipeId;
        }

        @Override public void apply()          { RecipeRegistry.removeRecipe(machineId, recipeId); }
        @Override public boolean canUndo()     { return false; } // 简单实现：移除不支持撤销
        @Override public void undo()           {}
        @Override public String describe()     { return "Removing MultiBlocky recipe " + recipeId; }
        @Override public String describeUndo() { return ""; }
        @Override public Object getOverrideKey(){ return null; }
    }

    // ── 类型转换 ──────────────────────────────────────────────────────────────

    private static ItemStack toItem(IItemStack stack) {
        if (stack == null) return null;
        return (ItemStack) stack.getInternal();
    }

    private static FluidStack toFluid(ILiquidStack stack) {
        if (stack == null) return null;
        return (FluidStack) stack.getInternal();
    }
}
