package net.torosamy.safeTrade.listener

import net.torosamy.safeTrade.trade.Trade
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.event.inventory.InventoryType

class ClickInventoryListener : Listener {
    @EventHandler
    fun inventoryClickInventoryEvent(event: InventoryClickEvent) {
        val player: Player = event.whoClicked as? Player ?: return

        val inventory = event.clickedInventory ?: return

        val holder = event.inventory.holder ?: return

        val trade: Trade = holder as? Trade ?: return

        val slot = event.slot

        if (trade.receiverToggleConfirm(player, slot)) {
            event.isCancelled = true
            return
        }

        if (trade.senderToggleConfirm(player, slot)) {
            event.isCancelled = true
            return
        }

        if (inventory.type != InventoryType.PLAYER) {
            return
        }

        if (trade.canClick(player, slot)) {
            return
        }

        event.isCancelled = true
    }

    @EventHandler
    fun inventoryDragEvent(event: InventoryDragEvent) {
        if (event.whoClicked !is Player) return

        if (event.inventory.holder !is Trade) return

        event.isCancelled = true
    }
}