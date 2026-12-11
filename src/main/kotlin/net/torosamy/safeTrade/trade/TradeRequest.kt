package net.torosamy.safeTrade.trade

import net.torosamy.safeTrade.api.TradeAPI
import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.torosamyCore.request.BaseRequest
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.entity.Player

class TradeRequest(sender: Player, receiver: Player) :
    BaseRequest(sender, receiver, ConfigUtil.mainConfig.cancelSecond) {


    override fun onSend() {
        val seconds = ConfigUtil.mainConfig.cancelSecond.toString()

        sender.sendMessage(MessageUtil.component(receiver,ConfigUtil.langConfig.tradeSenderRequestMessage.replace("%expired%", seconds)))
        sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSenderRequestCancelMessage,
            ConfigUtil.langConfig.tradeSenderRequestCancelHover,
            ConfigUtil.langConfig.tradeSenderRequestCancelCommand
        ))

        receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.tradeReceiverRequestMessage.replace("%expired%", seconds)))
        receiver.sendMessage(MessageUtil.component(sender,
            ConfigUtil.langConfig.tradeReceiverRequestAcceptMessage,
            ConfigUtil.langConfig.tradeReceiverRequestAcceptHover,
            ConfigUtil.langConfig.tradeReceiverRequestAcceptCommand
        ))
        receiver.sendMessage(MessageUtil.component(sender,
            ConfigUtil.langConfig.tradeReceiverRequestDenyMessage,
            ConfigUtil.langConfig.tradeReceiverRequestDenyHover,
            ConfigUtil.langConfig.tradeReceiverRequestDenyCommand
        ))
    }

    override fun onReverseRequestRefused() {
        return
    }

    override fun onDuplicateRequestRefused() {
        return
    }

    override fun onSendSelf() {
        sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.selfError));
    }

    override fun onAccept() {
        val trade = TradeAPI.startTrade(sender, receiver)

        if (trade == null) {
            receiver.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.isTrading))
            sender.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.isTrading))
            return
        }

        trade.openMenu()
        sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSenderAccept));
        receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.tradeReceiverAccept));
    }

    override fun onAutoCancel() {
        if (sender.isOnline) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSenderExpired))
        }

        if (receiver.isOnline) {
            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.tradeReceiverExpired))
        }
    }

    override fun onManualCancel() {
        if (sender.isOnline) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSenderCancel))
        }

        if (receiver.isOnline) {
            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.tradeReceiverCancel))
        }
    }

    override fun onDeny() {
        if (sender.isOnline) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeSenderDeny))
        }

        if (receiver.isOnline) {
            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.tradeReceiverDeny))
        }
    }
}