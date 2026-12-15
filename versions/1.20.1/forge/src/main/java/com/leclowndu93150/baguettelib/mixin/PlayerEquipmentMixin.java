package com.leclowndu93150.baguettelib.mixin;

import com.leclowndu93150.baguettelib.event.inventory.InventoryUpdateEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerEquipmentMixin {

    @Inject(method = "setItemSlot", at = @At("HEAD"))
    private void onSetItemSlot(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
        Player self = (Player) (Object) this;

        if (self.level().isClientSide) {
            return;
        }

        int slotIndex = getSlotIndex(slot);
        if (slotIndex == -1) {
            return;
        }

        ItemStack oldStack = self.getItemBySlot(slot);

        if (ItemStack.matches(oldStack, stack)) {
            return;
        }

        if (slot.getType() == EquipmentSlot.Type.ARMOR) {
            MinecraftForge.EVENT_BUS.post(new InventoryUpdateEvent.Armor(self, slot, slotIndex, oldStack, stack));
        } else if (slot.getType() == EquipmentSlot.Type.HAND) {
            MinecraftForge.EVENT_BUS.post(new InventoryUpdateEvent.Hands(self, slot, slotIndex, oldStack, stack));
        }

        MinecraftForge.EVENT_BUS.post(new InventoryUpdateEvent.All(self, slotIndex, oldStack, stack));
    }

    @Unique
    private static int getSlotIndex(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            return 0;
        } else if (slot == EquipmentSlot.OFFHAND) {
            return 40;
        } else if (slot == EquipmentSlot.FEET) {
            return 36;
        } else if (slot == EquipmentSlot.LEGS) {
            return 37;
        } else if (slot == EquipmentSlot.CHEST) {
            return 38;
        } else if (slot == EquipmentSlot.HEAD) {
            return 39;
        }
        return -1;
    }
}