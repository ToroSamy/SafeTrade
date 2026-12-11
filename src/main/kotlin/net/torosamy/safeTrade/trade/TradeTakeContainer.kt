package net.torosamy.safeTrade.trade

import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.Bukkit
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

class TradeTakeContainer : InventoryHolder {
    private val menu: Inventory

    constructor() {
        this.menu = Bukkit.createInventory(this,27, MessageUtil.component(ConfigUtil.langConfig.kitTitle))
    }

    override fun getInventory(): Inventory {
        return this.menu
    }
}