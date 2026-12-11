package net.torosamy.safeTrade.listener

import net.torosamy.safeTrade.api.TradeAPI
import net.torosamy.safeTrade.trade.Trade
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryCloseEvent

class CloseInventoryListener : Listener {
    @EventHandler
    fun closeInventory(event: InventoryCloseEvent) {
        val player = event.player as? Player ?: return

        val holder = event.inventory.holder ?: return

        val trade: Trade = holder as? Trade ?: return

        if (!trade.isComplete()) {
            trade.complete()
            trade.giveBackItem()
            trade.openKit()
            return
        }

        TradeAPI.removeTrade(player)
    }
}