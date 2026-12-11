package net.torosamy.safeTrade.commands

import net.torosamy.safeTrade.api.TradeAPI
import net.torosamy.safeTrade.trade.TradeRequest
import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.torosamyCore.request.RequestManager
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.entity.Player
import org.incendo.cloud.annotations.Argument
import org.incendo.cloud.annotations.Command
import org.incendo.cloud.annotations.CommandDescription
import org.incendo.cloud.annotations.Permission

class PlayerCommands {
    @Command(value = "trade send <player>")
    @Permission("safetrade.send")
    @CommandDescription("向玩家发起交易请求")
    fun sendTrade(sender: Player, @Argument("player") receiver: Player) {
        if (TradeAPI.isIgnored(sender.name, receiver.name)) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSelfIgnored))
            return
        }

        if (TradeAPI.isIgnored(receiver.name, sender.name)) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeOtherIgnored))
            return
        }

        RequestManager.sendRequest(TradeRequest(sender, receiver))
    }

    @Command(value = "trade cancel <player>")
    @Permission("safetrade.cancel")
    @CommandDescription("取消发往指定玩家的交易请求")
    fun cancelTrade(sender: Player, @Argument("player") receiver: Player) {
        if (RequestManager.cancelRequest(receiver.name, sender.name, TradeRequest::class.java)) {
            return
        }
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tradeRequestNotFound));
    }

    @Command(value = "trade accept <player>")
    @Permission("safetrade.accept")
    @CommandDescription("接受指定玩家发来的交易请求")
    fun acceptTrade(receiver: Player, @Argument("player") sender: Player) {
        if (TradeAPI.isIgnored(sender.name, receiver.name)) {
            receiver.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeOtherIgnored))
            return
        }

        if (TradeAPI.isIgnored(receiver.name, sender.name)) {
            receiver.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSelfIgnored))
            return
        }

        if (RequestManager.acceptRequest(receiver.name, sender.name, TradeRequest::class.java)) {
            return
        }
        receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tradeRequestNotFound));
    }

    @Command(value = "trade deny <player>")
    @Permission("safetrade.deny")
    @CommandDescription("拒绝指定玩家发来的交易请求")
    fun denyTrade(receiver: Player, @Argument("player") sender: Player) {
        if (TradeAPI.isIgnored(sender.name, receiver.name)) {
            receiver.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeOtherIgnored))
            return
        }

        if (TradeAPI.isIgnored(receiver.name, sender.name)) {
            receiver.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSelfIgnored))
            return
        }

        if (RequestManager.denyRequest(receiver.name, sender.name, TradeRequest::class.java)) {
            return
        }
        receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tradeRequestNotFound));
    }


    @Command(value = "trade ignore <player>")
    @Permission("safetrade.ignore")
    @CommandDescription("切换对某个玩家的屏蔽")
    fun ignorePlayer(sender: Player, @Argument("player") player: Player) {
        if (TradeAPI.updateIgnore(sender.name, player.name)) {
            RequestManager.clearByName(sender.name, player.name, TradeRequest::class.java)
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.addIgnore.replace("%player%", player.name)))
            return
        }

        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.removeIgnore.replace("%player%", player.name)))
    }
}