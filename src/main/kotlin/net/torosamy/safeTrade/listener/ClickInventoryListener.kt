package net.torosamy.safeTrade.listener

import net.torosamy.safeTrade.trade.Trade
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryAction
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.inventory.InventoryType
import org.bukkit.inventory.ItemStack

class ClickInventoryListener : Listener {
    @EventHandler(ignoreCancelled = true)
    fun inventoryClickInventoryEvent(event: InventoryClickEvent) {
        val player: Player = event.whoClicked as? Player ?: return

        val trade: Trade = event.view.topInventory.holder as? Trade ?: return

        if (trade.isFinished()) {
            event.isCancelled = true
            return
        }

        val clickedInventory = event.clickedInventory
        if (clickedInventory == null) {
            event.isCancelled = true
            return
        }

        val rawSlot = event.rawSlot
        val topSize = event.view.topInventory.size

        if (rawSlot in 0 until topSize) {
            event.isCancelled = true

            if (trade.isConfirmSlot(player, rawSlot)) {
                if (!hasItem(event.cursor)) {
                    trade.toggleConfirm(player)
                }
                return
            }

            if (event.isShiftClick || event.click == ClickType.DOUBLE_CLICK ||
                    event.action == InventoryAction.COLLECT_TO_CURSOR) {
                return
            }

            if (!trade.canClick(player, rawSlot)) return

            if (event.click != ClickType.LEFT && event.click != ClickType.RIGHT) return

            trade.resetConfirm(player)
            event.isCancelled = false
            return
        }

        if (clickedInventory.type != InventoryType.PLAYER) {
            event.isCancelled = true
            return
        }

        if (event.isShiftClick || event.click == ClickType.DOUBLE_CLICK ||
                event.action == InventoryAction.COLLECT_TO_CURSOR ||
                event.action == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
            event.isCancelled = true
        }
    }

    @EventHandler(ignoreCancelled = true)
    fun inventoryDragEvent(event: InventoryDragEvent) {
        val trade: Trade = event.view.topInventory.holder as? Trade ?: return

        if (trade.isFinished()) {
            event.isCancelled = true
            return
        }

        val topSize = event.view.topInventory.size
        if (event.rawSlots.any { it < topSize }) {
            event.isCancelled = true
        }
    }

    private fun hasItem(item: ItemStack?): Boolean {
        return item != null && item.type != Material.AIR && item.amount > 0
    }
}