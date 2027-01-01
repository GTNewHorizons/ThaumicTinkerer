/**
 * This class was created by <Vazkii>. It's distributed as part of the ThaumicTinkerer Mod.
 *
 * ThaumicTinkerer is Open Source and distributed under a Creative Commons Attribution-NonCommercial-ShareAlike 3.0
 * License (http://creativecommons.org/licenses/by-nc-sa/3.0/deed.en_GB)
 *
 * ThaumicTinkerer is a Derivative Work on Thaumcraft 4. Thaumcraft 4 (c) Azanor 2012
 * (http://www.minecraftforum.net/topic/1585216-)
 *
 * File Created @ [Dec 29, 2013, 10:37:08 PM (GMT)]
 */
package thaumic.tinkerer.common.block.tile.container.kami;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import thaumcraft.common.container.InventoryFocusPouch;
import thaumcraft.common.items.wands.ItemFocusPouch;
import thaumic.tinkerer.common.block.tile.container.ContainerPlayerInv;
import thaumic.tinkerer.common.block.tile.container.slot.kami.SlotNoPouches;

public class ContainerIchorPouch extends ContainerPlayerInv {

    public IInventory inv = new InventoryIchorPouch(this);
    EntityPlayer player;
    ItemStack pouch;
    int blockSlot;
    private boolean unsaved;

    public ContainerIchorPouch(EntityPlayer player, ItemStack bag) {
        super(player.inventory);
        pouch = bag;
        this.player = player;
        blockSlot = player.inventory.currentItem + 27 + 13 * 9;
        for (int y = 0; y < 9; y++)
            for (int x = 0; x < 13; x++) addSlotToContainer(new PouchSlot(inv, y * 13 + x, 12 + x * 18, 8 + y * 18));
        initPlayerInv();

        if (!player.worldObj.isRemote) try {
            ((InventoryIchorPouch) inv).stackList = ((ItemFocusPouch) pouch.getItem()).getInventory(pouch);
        } catch (Exception ignored) {}
    }

    @Override
    public void initPlayerInv() {
        int ys = getInvYStart();
        int xs = getInvXStart();
        int held = player.inventory.currentItem;

        for (int x = 0; x < 3; ++x) for (int y = 0; y < 9; ++y)
            addSlotToContainer(new Slot(player.inventory, y + x * 9 + 9, xs + y * 18, ys + x * 18));

        for (int x = 0; x < 9; ++x) {
            if (x == held) {
                addSlotToContainer(new Slot(player.inventory, x, xs + x * 18, ys + 58) {

                    @Override
                    public boolean canTakeStack(EntityPlayer p) {
                        return false;
                    }
                });
            } else {
                addSlotToContainer(new Slot(player.inventory, x, xs + x * 18, ys + 58));
            }
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer par1EntityPlayer, int slot) {
        if (slot == blockSlot) return null;

        ItemStack stack = null;
        Slot slotObject = (Slot) inventorySlots.get(slot);
        if (slotObject != null && slotObject.getHasStack()) {
            ItemStack stackInSlot = slotObject.getStack();
            stack = stackInSlot.copy();
            if (slot < 13 * 9) {
                if (!inv.isItemValidForSlot(slot, stackInSlot)
                        || !mergeItemStack(stackInSlot, 13 * 9, inventorySlots.size(), true))
                    return null;
            } else if (!inv.isItemValidForSlot(slot, stackInSlot) || !mergeItemStack(stackInSlot, 0, 13 * 9, false)) {
                return null;
            }
            if (stackInSlot.stackSize == 0) slotObject.putStack(null);
            else slotObject.onSlotChanged();
        }

        return stack;
    }

    @Override
    public ItemStack slotClick(int par1, int par2, int par3, EntityPlayer par4EntityPlayer) {
        // The open pouch has to stay in the hand, so its number key does nothing either
        if (par1 == blockSlot || par3 == 2 && par2 == getHeldSlot() || !canInteractWith(par4EntityPlayer)) {
            return null;
        }

        ItemStack stack = super.slotClick(par1, par2, par3, par4EntityPlayer);
        if (!this.player.worldObj.isRemote) {
            saveInventory();
        }
        return stack;
    }

    @Override
    public void onContainerClosed(EntityPlayer par1EntityPlayer) {
        super.onContainerClosed(par1EntityPlayer);
        if (unsaved && !player.worldObj.isRemote && hasPouch()) {
            saveInventory();
        }
    }

    // Not every change is a click, sorting mods move items between slots themselves
    @Override
    public void onCraftMatrixChanged(IInventory changed) {
        unsaved = true;
    }

    @Override
    public void detectAndSendChanges() {
        if (unsaved && !player.worldObj.isRemote && hasPouch()) {
            saveInventory();
        }
        super.detectAndSendChanges();
    }

    private void saveInventory() {
        ((ItemFocusPouch) pouch.getItem()).setInventory(pouch, ((InventoryIchorPouch) inv).stackList);
        if (player == null) return;
        player.inventory.setInventorySlotContents(getHeldSlot(), pouch);
        player.inventory.markDirty();
        unsaved = false;
    }

    private int getHeldSlot() {
        return blockSlot - 27 - 13 * 9;
    }

    private boolean hasPouch() {
        ItemStack stack = player.inventory.getStackInSlot(getHeldSlot());
        // The server swaps the held stack for a copy when the pouch is opened
        if (stack != null && stack != pouch && ItemStack.areItemStacksEqual(stack, pouch)) pouch = stack;
        return stack != null && stack == pouch;
    }

    @Override
    public boolean canInteractWith(EntityPlayer entityplayer) {
        return entityplayer.worldObj.isRemote || player.inventory.currentItem == getHeldSlot() && hasPouch();
    }

    @Override
    public int getInvXStart() {
        return 48;
    }

    @Override
    public int getInvYStart() {
        return 177;
    }

    // Nothing goes in or out once the pouch has left its slot, the window only closes on the next tick
    private class PouchSlot extends SlotNoPouches {

        public PouchSlot(IInventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public ItemStack getStack() {
            return player.worldObj.isRemote || hasPouch() ? super.getStack() : null;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return (player.worldObj.isRemote || hasPouch()) && super.isItemValid(stack);
        }
    }

    private static class InventoryIchorPouch extends InventoryFocusPouch {

        public InventoryIchorPouch(Container par1Container) {
            super(par1Container);
            stackList = new ItemStack[13 * 9];
        }

        @Override
        public int getInventoryStackLimit() {
            return 64;
        }

        @Override
        public boolean isItemValidForSlot(int i, ItemStack itemstack) {
            return itemstack != null && !(itemstack.getItem() instanceof ItemFocusPouch);
        }
    }
}
