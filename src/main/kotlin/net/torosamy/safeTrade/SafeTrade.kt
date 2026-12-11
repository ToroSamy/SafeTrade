package net.torosamy.safeTrade

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import net.torosamy.safeTrade.api.TradeAPI
import net.torosamy.safeTrade.utils.CommandUtil
import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.safeTrade.utils.ListenerUtil
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

class SafeTrade : JavaPlugin() {
    companion object{
        private lateinit var plugin: SafeTrade

        fun getComponent(player: Player, message: String, hoverMessage: String, command: String): Component {
            return MessageUtil.component(player, message)
                .hoverEvent(HoverEvent.showText(MessageUtil.component(player, hoverMessage)))
                .clickEvent(ClickEvent.runCommand(command))
        }

        fun getPlugin(): SafeTrade {
            return plugin
        }
    }

    override fun onEnable() {
        plugin = this
        ConfigUtil.initConfig()
        ConfigUtil.reloadConfig()
        CommandUtil.registerCommand()
        ListenerUtil.registerListener()
        TradeAPI.loadFile()

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a插件 &eSafeTrade &a成功开启喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&a作者 &eTorosamy|yweiyang"))
    }

    override fun onDisable() {
        TradeAPI.abortAllTrades()
        ConfigUtil.saveConfig()
        TradeAPI.saveFile()

        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c插件 &eSafeTrade &c成功关闭喵~"))
        Bukkit.getConsoleSender().sendMessage(MessageUtil.component("&b[服务器娘]&c作者 &eTorosamy|yweiyang"))
    }


}
