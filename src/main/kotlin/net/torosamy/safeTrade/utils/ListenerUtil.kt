package net.torosamy.safeTrade.utils

import net.torosamy.safeTrade.SafeTrade
import net.torosamy.safeTrade.listener.*

object ListenerUtil {
    fun registerListener() {
        SafeTrade.getPlugin().server.pluginManager.registerEvents(InteractEntityListener(), SafeTrade.getPlugin())
        SafeTrade.getPlugin().server.pluginManager.registerEvents(ClickInventoryListener(), SafeTrade.getPlugin())
        SafeTrade.getPlugin().server.pluginManager.registerEvents(CloseInventoryListener(), SafeTrade.getPlugin())
        SafeTrade.getPlugin().server.pluginManager.registerEvents(QuitServerListener(), SafeTrade.getPlugin())
        SafeTrade.getPlugin().server.pluginManager.registerEvents(PickItemListener(), SafeTrade.getPlugin())
    }
}