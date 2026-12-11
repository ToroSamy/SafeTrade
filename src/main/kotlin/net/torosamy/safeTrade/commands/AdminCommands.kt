package net.torosamy.safeTrade.commands

import net.torosamy.safeTrade.api.TradeAPI
import net.torosamy.safeTrade.trade.TradeRequest
import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.torosamyCore.request.RequestManager
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.command.CommandSender
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Permission

class AdminCommands {
    @Command(value = "trade reload")
    @Permission("safetrade.reload")
    @CommandDescription("重载SafeTrade配置文件")
    fun reloadConfig(sender: CommandSender) {
        RequestManager.clear(TradeRequest::class.java)
        ConfigUtil.reloadConfig()
        TradeAPI.loadFile()
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.reloadMessage))
    }
}