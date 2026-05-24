package com.example.multiblocky.tile;

import com.example.multiblocky.MultiBlocky;
import com.example.multiblocky.crafting.MachineRecipe;
import com.example.multiblocky.energy.EnergyStorage;
import com.example.multiblocky.energy.IEnergyHandler;
import com.example.multiblocky.gui.GuiConfig;
import com.example.multiblocky.machine.MachineDefinition;
import com.example.multiblocky.machine.MachineDefinitionRegistry;
import com.example.multiblocky.network.PacketControllerSync;
import com.example.multiblocky.common.registry.RecipeRegistry;
import cofh.api.energy.IEnergyReceiver;
import cofh.api.energy.IEnergyProvider;
import cpw.mods.fml.common.Optional;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * 多方块机器控制器 TileEntity。
 *
 * <p>功能概述：
 * <ul>
 *   <li>物品槽（由 machineId 对应 JSON 中 gui.slots 决定数量，默认 4 输入 4 输出）。</li>
 *   <li>流体槽（各 2 个，各 16000 mB）。</li>
 *   <li>能量存储（100,000 RF 容量）。</li>
 *   <li>普通配方：消耗物品/流体，消耗能量，产出物品/流体。</li>
 *   <li>发电机配方：消耗物品/流体，产出能量（energy_output > 0），并向相邻能量接收器输出。</li>
 *   <li>每 20 tick 检查一次结构完整性；每 tick 处理配方。</li>
 *   <li>客户端通过 {@link PacketControllerSync} 同步状态。</li>
 * </ul>
 */
@Optional.InterfaceList({
    @Optional.Interface(iface = "cofh.api.energy.IEnergyReceiver", modid = "CoFHCore"),
    @Optional.Interface(iface = "cofh.api.energy.IEnergyProvider",  modid = "CoFHCore")
})
public class TileMachineController extends TileEntity
        implements IEnergyHandler, IEnergyReceiver, IEnergyProvider, IInventory, IFluidHandler {

    // ── 常量 ─────────────────────────────────────────────────────────────────
    private static final int DEFAULT_ITEM_SLOTS   = 8;  // 前4输入，后4输出
    private static final int INPUT_SLOTS          = 4;
    private static final int OUTPUT_SLOTS         = 4;
    private static final int FLUID_TANKS          = 4;  // 前2输入，后2输出
    private static final int TANK_CAPACITY        = 16000;
    private static final int ENERGY_CAPACITY      = 100000;
    private static final int ENERGY_MAX_RECEIVE   = 2000;
    private static final int ENERGY_MAX_EXTRACT   = 2000;
    private static final int SYNC_INTERVAL        = 20; // 每 N tick 检查结构 & 广播同步

    // ── 字段 ─────────────────────────────────────────────────────────────────
    private String machineId = "";
    private boolean isFormed = false;
    private boolean isRunning = false; // 机器运行状态（启动/停止）
    private boolean isBound = false; // 是否已通过绑定棒绑定
    private int progress     = 0;
    private int maxProgress  = 0;
    private int currentEnergyOutput = 0; // 当前发电机每 tick 产出

    // 物品槽：[0..INPUT_SLOTS-1] 输入，[INPUT_SLOTS..] 输出
    private ItemStack[] itemSlots = new ItemStack[DEFAULT_ITEM_SLOTS];

    // 流体槽：[0..1] 输入，[2..3] 输出
    private FluidTank[] fluidTanks = new FluidTank[FLUID_TANKS];

    // 能量存储（接收与输出共用同一个储能，方向由配方类型决定）
    protected EnergyStorage energyStorage = new EnergyStorage(ENERGY_CAPACITY, ENERGY_MAX_RECEIVE, ENERGY_MAX_EXTRACT);

    // ── 构造 ─────────────────────────────────────────────────────────────────
    public TileMachineController() {
        for (int i = 0; i < FLUID_TANKS; i++) {
            fluidTanks[i] = new FluidTank(TANK_CAPACITY);
        }
    }

    // ── NBT ──────────────────────────────────────────────────────────────────
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        machineId           = nbt.getString("MachineId");
        isFormed            = nbt.getBoolean("IsFormed");
        isRunning           = nbt.getBoolean("IsRunning");
        isBound             = nbt.getBoolean("IsBound");
        progress            = nbt.getInteger("Progress");
        maxProgress         = nbt.getInteger("MaxProgress");
        currentEnergyOutput = nbt.getInteger("CurrentEnergyOutput");
        energyStorage.readFromNBT(nbt);

        // 物品槽
        NBTTagList itemList = nbt.getTagList("ItemSlots", 10);
        for (int i = 0; i < itemList.tagCount(); i++) {
            NBTTagCompound tag = itemList.getCompoundTagAt(i);
            int slot = tag.getByte("Slot") & 0xFF;
            if (slot < itemSlots.length) {
                itemSlots[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
        }

        // 流体槽
        for (int i = 0; i < FLUID_TANKS; i++) {
            NBTTagCompound ft = nbt.getCompoundTag("FluidTank" + i);
            fluidTanks[i].readFromNBT(ft);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setString("MachineId", machineId);
        nbt.setBoolean("IsFormed", isFormed);
        nbt.setBoolean("IsRunning", isRunning);
        nbt.setBoolean("IsBound", isBound);
        nbt.setInteger("Progress", progress);
        nbt.setInteger("MaxProgress", maxProgress);
        nbt.setInteger("CurrentEnergyOutput", currentEnergyOutput);
        energyStorage.writeToNBT(nbt);

        // 物品槽
        NBTTagList itemList = new NBTTagList();
        for (int i = 0; i < itemSlots.length; i++) {
            if (itemSlots[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                itemSlots[i].writeToNBT(tag);
                itemList.appendTag(tag);
            }
        }
        nbt.setTag("ItemSlots", itemList);

        // 流体槽
        for (int i = 0; i < FLUID_TANKS; i++) {
            NBTTagCompound ft = new NBTTagCompound();
            fluidTanks[i].writeToNBT(ft);
            nbt.setTag("FluidTank" + i, ft);
        }
    }

    // ── 每 tick 逻辑 ─────────────────────────────────────────────────────────
    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;

        long worldTime = worldObj.getTotalWorldTime();

        // 定期检查结构
        if (worldTime % SYNC_INTERVAL == 0) {
            checkStructure();
            sendSyncPacket();
        }

        if (!isFormed) return;
        if (!isRunning) return; // 机器未启动，不处理配方

        if (progress > 0) {
            tickRecipe();
        } else {
            tryStartRecipe();
        }
    }

    // ── 结构检查 ─────────────────────────────────────────────────────────────
    public boolean checkStructure() {
        if (machineId.isEmpty()) return false;
        if (!isBound) return false; // 未绑定的机器不检查结构
        MachineDefinition def = MachineDefinitionRegistry.get(machineId);
        if (def == null) { setFormed(false); return false; }

        int facing = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        boolean formed = def.getStructure().checkStructure(worldObj, xCoord, yCoord, zCoord, facing);
        if (formed != isFormed) setFormed(formed);
        return formed;
    }

    public void setFormed(boolean formed) {
        this.isFormed = formed;
        if (!formed) { progress = 0; maxProgress = 0; currentEnergyOutput = 0; isRunning = false; }
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    // ── 运行状态控制 ─────────────────────────────────────────────────────────
    public boolean isRunning() {
        return isRunning;
    }

    public void toggleRunning() {
        this.isRunning = !this.isRunning;
        if (!this.isRunning) {
            // 停止时重置进度
            progress = 0;
            maxProgress = 0;
            currentEnergyOutput = 0;
        }
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        sendSyncPacket();
    }

    // ── 配方启动 ─────────────────────────────────────────────────────────────
    private void tryStartRecipe() {
        List<ItemStack>  items  = collectInputItems();
        List<FluidStack> fluids = collectInputFluids();

        MachineRecipe recipe = RecipeRegistry.findMatchingRecipe(machineId, items, fluids);
        if (recipe == null) return;

        progress    = recipe.getDuration();
        maxProgress = recipe.getDuration();
        currentEnergyOutput = recipe.getEnergyOutput();
        markDirty();
    }

    // ── 配方 tick ─────────────────────────────────────────────────────────────
    private void tickRecipe() {
        // 查找与当前状态匹配的配方（用已找到 maxProgress 对应的那条）
        List<ItemStack>  items  = collectInputItems();
        List<FluidStack> fluids = collectInputFluids();
        MachineRecipe recipe = RecipeRegistry.findMatchingRecipe(machineId, items, fluids);

        if (recipe == null) {
            // 原料被取走，中断
            progress = 0; maxProgress = 0; currentEnergyOutput = 0;
            markDirty();
            return;
        }

        if (recipe.isGenerator()) {
            // ── 发电机：每 tick 往外输出能量 ────────────────────────────────
            int toOutput = recipe.getEnergyOutput();
            // 先存到自身 buffer
            int stored = energyStorage.receiveEnergy(toOutput, false);
            // 再推给相邻方块
            pushEnergyToNeighbors();
            progress--;
        } else {
            // ── 耗能机器：每 tick 消耗能量 ───────────────────────────────────
            int needed = recipe.getEnergyPerTick();
            if (needed > 0) {
                int got = energyStorage.extractEnergy(needed, true);
                if (got < needed) return; // 能量不足，暂停
                energyStorage.extractEnergy(needed, false);
            }
            progress--;
        }

        if (progress <= 0) {
            finishRecipe(recipe);
        }
        markDirty();
    }

    // ── 配方完成 ─────────────────────────────────────────────────────────────
    private void finishRecipe(MachineRecipe recipe) {
        // 消耗输入物品
        for (ItemStack req : recipe.getItemInputs()) {
            consumeItem(req);
        }
        // 消耗输入流体
        for (FluidStack req : recipe.getFluidInputs()) {
            consumeFluid(req);
        }
        // 输出物品
        for (ItemStack out : recipe.getItemOutputs()) {
            insertOutput(out.copy());
        }
        // 输出流体
        for (FluidStack out : recipe.getFluidOutputs()) {
            insertFluidOutput(out.copy());
        }

        progress = 0; maxProgress = 0; currentEnergyOutput = 0;
        markDirty();
    }

    // ── 能量输出（发电机推送） ────────────────────────────────────────────────
    private void pushEnergyToNeighbors() {
        int stored = energyStorage.getEnergyStored();
        if (stored <= 0) return;

        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            TileEntity te = worldObj.getTileEntity(
                xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);

            if (te instanceof IEnergyHandler) {
                IEnergyHandler handler = (IEnergyHandler) te;
                if (handler.canReceive()) {
                    int toSend = energyStorage.extractEnergy(ENERGY_MAX_EXTRACT, true);
                    if (toSend <= 0) break;
                    int accepted = handler.receiveEnergy(toSend, false);
                    energyStorage.extractEnergy(accepted, false);
                }
            }
        }
    }

    // ── 物品槽辅助 ────────────────────────────────────────────────────────────
    private List<ItemStack> collectInputItems() {
        List<ItemStack> list = new ArrayList<ItemStack>();
        for (int i = 0; i < INPUT_SLOTS; i++) {
            if (itemSlots[i] != null) list.add(itemSlots[i]);
        }
        return list;
    }

    private void consumeItem(ItemStack req) {
        int remaining = req.stackSize;
        for (int i = 0; i < INPUT_SLOTS && remaining > 0; i++) {
            if (itemSlots[i] != null && MachineRecipe.itemMatches(req, itemSlots[i])) {
                int take = Math.min(remaining, itemSlots[i].stackSize);
                itemSlots[i].stackSize -= take;
                remaining -= take;
                if (itemSlots[i].stackSize <= 0) itemSlots[i] = null;
            }
        }
    }

    private void insertOutput(ItemStack out) {
        for (int i = INPUT_SLOTS; i < itemSlots.length; i++) {
            if (itemSlots[i] == null) {
                itemSlots[i] = out;
                return;
            }
            if (itemSlots[i].isItemEqual(out)) {
                int space = itemSlots[i].getMaxStackSize() - itemSlots[i].stackSize;
                if (space > 0) {
                    int add = Math.min(space, out.stackSize);
                    itemSlots[i].stackSize += add;
                    out.stackSize -= add;
                    if (out.stackSize <= 0) return;
                }
            }
        }
        // 输出槽满则丢弃（可扩展为弹出）
    }

    // ── 流体槽辅助 ────────────────────────────────────────────────────────────
    private List<FluidStack> collectInputFluids() {
        List<FluidStack> list = new ArrayList<FluidStack>();
        for (int i = 0; i < 2; i++) {
            FluidStack fs = fluidTanks[i].getFluid();
            if (fs != null && fs.amount > 0) list.add(fs);
        }
        return list;
    }

    private void consumeFluid(FluidStack req) {
        if (req == null) return;
        int remaining = req.amount;
        for (int i = 0; i < 2 && remaining > 0; i++) {
            FluidStack fs = fluidTanks[i].getFluid();
            if (fs != null && fs.getFluid() == req.getFluid()) {
                int drain = Math.min(remaining, fs.amount);
                fluidTanks[i].drain(drain, true);
                remaining -= drain;
            }
        }
    }

    private void insertFluidOutput(FluidStack out) {
        for (int i = 2; i < FLUID_TANKS; i++) {
            int filled = fluidTanks[i].fill(out, true);
            out.amount -= filled;
            if (out.amount <= 0) return;
        }
    }

    // ── 网络同步 ─────────────────────────────────────────────────────────────
    private void sendSyncPacket() {
        MultiBlocky.NETWORK.sendToDimension(
            new PacketControllerSync(this),
            worldObj.provider.dimensionId);
    }

    // ── 客户端 setter（仅 PacketControllerSync 使用） ────────────────────────
    public void setProgressClient(int progress, int maxProgress) {
        this.progress = progress; this.maxProgress = maxProgress;
    }
    public void setEnergyClient(int stored, int max) {
        energyStorage.setEnergyStored(stored);
    }
    public void setCurrentEnergyOutputClient(int val) { this.currentEnergyOutput = val; }

    // ── GUI 相关 ─────────────────────────────────────────────────────────────
    public GuiConfig getGuiConfig() {
        MachineDefinition def = MachineDefinitionRegistry.get(machineId);
        if (def != null) return def.getGuiConfig();
        return GuiConfig.createDefault(MultiBlocky.MODID);
    }

    public boolean canPlayerUse(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= 64.0;
    }

    // ── Getter / Setter ───────────────────────────────────────────────────────
    public String getMachineId()          { return machineId; }
    public void   setMachineId(String id) { this.machineId = id; markDirty(); }
    public boolean isFormed()             { return isFormed; }
    public boolean isBound()              { return isBound; }
    public int getProgress()              { return progress; }
    public int getMaxProgress()           { return maxProgress; }
    public int getCurrentEnergyOutput()   { return currentEnergyOutput; }
    public net.minecraft.world.World getWorldObj() { return worldObj; }

    /**
     * 绑定机器到控制器（由绑定棒调用）
     */
    public void bindMachine(String machineId) {
        this.machineId = machineId;
        this.isBound = true;
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        // 立即检查结构
        checkStructure();
    }

    // ── IInventory ────────────────────────────────────────────────────────────
    @Override public int getSizeInventory()              { return itemSlots.length; }
    @Override public ItemStack getStackInSlot(int i)     { return itemSlots[i]; }
    @Override public void setInventorySlotContents(int i, ItemStack stack) {
        itemSlots[i] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit())
            stack.stackSize = getInventoryStackLimit();
        markDirty();
    }
    @Override public ItemStack decrStackSize(int slot, int amount) {
        if (itemSlots[slot] == null) return null;
        ItemStack ret;
        if (itemSlots[slot].stackSize <= amount) {
            ret = itemSlots[slot]; itemSlots[slot] = null;
        } else {
            ret = itemSlots[slot].splitStack(amount);
        }
        markDirty(); return ret;
    }
    @Override public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack s = itemSlots[slot]; itemSlots[slot] = null; return s;
    }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUseableByPlayer(EntityPlayer p) { return canPlayerUse(p); }
    @Override public void openInventory()  {}
    @Override public void closeInventory() {}
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return slot < INPUT_SLOTS; }
    @Override public String getInventoryName() { return StatCollector.translateToLocal("tile.multiblocky.machine_controller.name"); }
    @Override public boolean hasCustomInventoryName() { return false; }

    // ── IFluidHandler ─────────────────────────────────────────────────────────
    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        if (resource == null) return 0;
        // 填入输入槽 [0, 1]
        for (int i = 0; i < 2; i++) {
            int filled = fluidTanks[i].fill(resource, doFill);
            if (filled > 0) return filled;
        }
        return 0;
    }
    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        if (resource == null) return null;
        // 从输出槽 [2, 3] 取出
        for (int i = 2; i < FLUID_TANKS; i++) {
            if (fluidTanks[i].getFluid() != null
                    && fluidTanks[i].getFluid().isFluidEqual(resource)) {
                return fluidTanks[i].drain(resource.amount, doDrain);
            }
        }
        return null;
    }
    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        for (int i = 2; i < FLUID_TANKS; i++) {
            FluidStack fs = fluidTanks[i].drain(maxDrain, doDrain);
            if (fs != null && fs.amount > 0) return fs;
        }
        return null;
    }
    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid) { return true; }
    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid) { return true; }
    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from) {
        FluidTankInfo[] info = new FluidTankInfo[FLUID_TANKS];
        for (int i = 0; i < FLUID_TANKS; i++) info[i] = fluidTanks[i].getInfo();
        return info;
    }

    // ── IEnergyHandler ────────────────────────────────────────────────────────
    @Override public int receiveEnergy(int maxReceive, boolean simulate) {
        int r = energyStorage.receiveEnergy(maxReceive, simulate);
        if (!simulate && r > 0) markDirty();
        return r;
    }
    @Override public int extractEnergy(int maxExtract, boolean simulate) {
        int r = energyStorage.extractEnergy(maxExtract, simulate);
        if (!simulate && r > 0) markDirty();
        return r;
    }
    @Override public int getEnergyStored()    { return energyStorage.getEnergyStored(); }
    @Override public int getMaxEnergyStored() { return energyStorage.getMaxEnergyStored(); }
    @Override public boolean canReceive()     { return isFormed && currentEnergyOutput == 0; }
    @Override public boolean canExtract()     { return isFormed && currentEnergyOutput > 0; }

    // ── CoFH RF API (Optional) ────────────────────────────────────────────────
    @Optional.Method(modid = "CoFHCore")
    @Override public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) { return receiveEnergy(maxReceive, simulate); }
    @Optional.Method(modid = "CoFHCore")
    @Override public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) { return extractEnergy(maxExtract, simulate); }
    @Optional.Method(modid = "CoFHCore")
    @Override public int getEnergyStored(ForgeDirection from)    { return getEnergyStored(); }
    @Optional.Method(modid = "CoFHCore")
    @Override public int getMaxEnergyStored(ForgeDirection from) { return getMaxEnergyStored(); }
    @Optional.Method(modid = "CoFHCore")
    @Override public boolean canConnectEnergy(ForgeDirection from) { return isFormed; }
}
