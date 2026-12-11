package net.torosamy.safeTrade.listener

import net.torosamy.safeTrade.trade.Trade
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryCloseEvent

class CloseInventoryListener : Listener {
    @EventHandler
    fun closeInventory(event: InventoryCloseEvent) {
        val trade: Trade = event.inventory.holder as? Trade ?: return

        if (trade.isFinished()) return

        trade.abort()
    }
}