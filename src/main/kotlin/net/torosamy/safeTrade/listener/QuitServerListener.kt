package net.torosamy.safeTrade.listener

import net.torosamy.safeTrade.api.TradeAPI
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent

class QuitServerListener : Listener {
    @EventHandler
    fun playerOnQuit(event: PlayerQuitEvent) {
        val trade = TradeAPI.getTrade(event.player) ?: return

        trade.abort()
    }
}