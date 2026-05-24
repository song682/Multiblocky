package com.example.multiblocky.tile;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * 物品输出TileEntity
 */
public class TileItemOutput extends TileEntity implements ISidedInventory {
    
    private int tier = 0;
    private ItemStack[] inventory;
    
    // 不同等级的槽位数量
    private static final int[] SLOT_COUNTS = {1, 2, 4, 6, 9};
    
    public TileItemOutput() {
        this.inventory = new ItemStack[SLOT_COUNTS[0]];
    }
    
    public void setTier(int tier) {
        if (tier >= 0 && tier < SLOT_COUNTS.length) {
            this.tier = tier;
            // 创建新库存并保留原有物品
            ItemStack[] oldInventory = inventory;
            this.inventory = new ItemStack[SLOT_COUNTS[tier]];
            for (int i = 0; i < Math.min(oldInventory.length, inventory.length); i++) {
                inventory[i] = oldInventory[i];
            }
        }
    }
    
    public int getTier() {
        return tier;
    }
    
    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.tier = nbt.getInteger("Tier");
        setTier(tier);
        
        NBTTagList tagList = nbt.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < tagList.tagCount(); i++) {
            NBTTagCompound itemTag = tagList.getCompoundTagAt(i);
            int slot = itemTag.getByte("Slot");
            if (slot >= 0 && slot < inventory.length) {
                inventory[slot] = ItemStack.loadItemStackFromNBT(itemTag);
            }
        }
    }
    
    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("Tier", tier);
        
        NBTTagList tagList = new NBTTagList();
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) i);
                inventory[i].writeToNBT(itemTag);
                tagList.appendTag(itemTag);
            }
        }
        nbt.setTag("Items", tagList);
    }
    
    @Override
    public void updateEntity() {
        if (!worldObj.isRemote) {
            // 尝试向相邻的物品接收器输出物品
            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                TileEntity tile = worldObj.getTileEntity(
                    xCoord + dir.offsetX, yCoord + dir.offsetY, zCoord + dir.offsetZ);
                if (tile instanceof ISidedInventory && tile != this) {
                    ISidedInventory targetInv = (ISidedInventory) tile;
                    int[] targetSlots = targetInv.getAccessibleSlotsFromSide(dir.getOpposite().ordinal());
                    
                    for (int i = 0; i < inventory.length; i++) {
                        if (inventory[i] != null) {
                            ItemStack stack = inventory[i].copy();
                            stack.stackSize = 1;
                            
                            for (int targetSlot : targetSlots) {
                                if (targetInv.canInsertItem(targetSlot, stack, dir.getOpposite().ordinal())) {
                                    ItemStack existing = targetInv.getStackInSlot(targetSlot);
                                    if (existing == null) {
                                        targetInv.setInventorySlotContents(targetSlot, stack);
                                        decrStackSize(i, 1);
                                        break;
                                    } else if (existing.isItemEqual(stack) && 
                                               existing.stackSize < existing.getMaxStackSize()) {
                                        existing.stackSize++;
                                        decrStackSize(i, 1);
                                        targetInv.markDirty();
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    // ISidedInventory 实现
    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        int[] slots = new int[inventory.length];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
        }
        return slots;
    }
    
    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return slot < inventory.length;
    }
    
    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return slot < inventory.length;
    }
    
    @Override
    public int getSizeInventory() {
        return inventory.length;
    }
    
    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot < inventory.length ? inventory[slot] : null;
    }
    
    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (slot >= inventory.length || inventory[slot] == null) {
            return null;
        }
        
        if (inventory[slot].stackSize <= amount) {
            ItemStack stack = inventory[slot];
            inventory[slot] = null;
            markDirty();
            return stack;
        } else {
            ItemStack stack = inventory[slot].splitStack(amount);
            if (inventory[slot].stackSize == 0) {
                inventory[slot] = null;
            }
            markDirty();
            return stack;
        }
    }
    
    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (slot >= inventory.length) return null;
        ItemStack stack = inventory[slot];
        inventory[slot] = null;
        return stack;
    }
    
    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot < inventory.length) {
            inventory[slot] = stack;
            if (stack != null && stack.stackSize > getInventoryStackLimit()) {
                stack.stackSize = getInventoryStackLimit();
            }
            markDirty();
        }
    }
    
    @Override
    public String getInventoryName() {
        return "container.multiblocky.item_output";
    }
    
    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }
    
    @Override
    public int getInventoryStackLimit() {
        return 64;
    }
    
    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this &&
               player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= 64.0;
    }
    
    @Override
    public void openInventory() {
    }
    
    @Override
    public void closeInventory() {
    }
    
    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot < inventory.length;
    }
}
