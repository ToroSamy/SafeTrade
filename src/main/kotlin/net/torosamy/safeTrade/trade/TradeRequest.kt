package net.torosamy.safeTrade.trade

import net.torosamy.safeTrade.SafeTrade
import net.torosamy.safeTrade.api.TradeAPI
import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.torosamyCore.request.BaseRequest
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.entity.Player

class TradeRequest(sender: Player, receiver: Player) :
    BaseRequest(sender, receiver, ConfigUtil.mainConfig.cancelSecond ?: DEFAULT_CANCEL_SECOND) {

    companion object {
        private const val DEFAULT_CANCEL_SECOND = 60
    }

    // RequestManager 默认以“类名:发送者”为 key，加入接收者后同一玩家可以同时向不同玩家发请求。
    override fun getKey(): String {
        return "${javaClass.name}:${sender.name}:${receiver.name}"
    }

    override fun onTryToSendSame() {
        sender.sendMessage(MessageUtil.component(sender, text(ConfigUtil.langConfig.tradeRequestRepeat)))
    }

    override fun onSend() {
        val seconds = (ConfigUtil.mainConfig.cancelSecond ?: DEFAULT_CANCEL_SECOND).toString()

        sender.sendMessage(MessageUtil.component(sender,
            text(ConfigUtil.langConfig.tradeRequestSenderMessage)
                .replace("%player_name%", receiver.name)
                .replace("%expired%", seconds)))

        sender.sendMessage(SafeTrade.getComponent(sender,
            text(ConfigUtil.langConfig.tradeRequestSenderCancelMessage),
            text(ConfigUtil.langConfig.tradeRequestSenderCancelHover),
            text(ConfigUtil.langConfig.tradeRequestSenderCancelCommand)
                .replace("%receiver_name%", receiver.name)))

        receiver.sendMessage(MessageUtil.component(receiver,
            text(ConfigUtil.langConfig.tradeRequestReceiverMessage)
                .replace("%player_name%", sender.name)
                .replace("%expired%", seconds)))

        receiver.sendMessage(SafeTrade.getComponent(receiver,
            text(ConfigUtil.langConfig.tradeRequestReceiverAcceptMessage),
            text(ConfigUtil.langConfig.tradeRequestReceiverAcceptHover),
            text(ConfigUtil.langConfig.tradeRequestReceiverAcceptCommand)
                .replace("%sender_name%", sender.name)))

        receiver.sendMessage(SafeTrade.getComponent(receiver,
            text(ConfigUtil.langConfig.tradeRequestReceiverDenyMessage),
            text(ConfigUtil.langConfig.tradeRequestReceiverDenyHover),
            text(ConfigUtil.langConfig.tradeRequestReceiverDenyCommand)
                .replace("%sender_name%", sender.name)))
    }

    override fun onAccept() {
        val trade = TradeAPI.startTrade(sender, receiver)

        if (trade == null) {
            receiver.sendMessage(MessageUtil.component(receiver, text(ConfigUtil.langConfig.isTrading)))
            sender.sendMessage(MessageUtil.component(sender, text(ConfigUtil.langConfig.isTrading)))
            return
        }

        trade.openMenu()
    }

    override fun onAutoCancel() {
        if (sender.isOnline) {
            sender.sendMessage(MessageUtil.component(sender,
                text(ConfigUtil.langConfig.tradeRequestSenderExpired)
                    .replace("%player_name%", receiver.name)))
        }

        if (receiver.isOnline) {
            receiver.sendMessage(MessageUtil.component(receiver,
                text(ConfigUtil.langConfig.tradeRequestReceiverExpired)
                    .replace("%player_name%", sender.name)))
        }
    }

    override fun onManualCancel() {
        if (sender.isOnline) {
            sender.sendMessage(MessageUtil.component(sender,
                text(ConfigUtil.langConfig.tradeRequestSenderCancel)
                    .replace("%player_name%", receiver.name)))
        }

        if (receiver.isOnline) {
            receiver.sendMessage(MessageUtil.component(receiver,
                text(ConfigUtil.langConfig.tradeRequestReceiverCancel)
                    .replace("%player_name%", sender.name)))
        }
    }

    override fun onDeny() {
        sender.sendMessage(MessageUtil.component(sender,
            text(ConfigUtil.langConfig.denySuccessSender)
                .replace("%receiver_name%", receiver.name)))

        receiver.sendMessage(MessageUtil.component(receiver,
            text(ConfigUtil.langConfig.denySuccessReceiver)
                .replace("%sender_name%", sender.name)))
    }

    override fun onSendFailedByRepeat() {
        sender.sendMessage(MessageUtil.component(sender, text(ConfigUtil.langConfig.tradeRequestRepeat)))
    }

    override fun onSendFailedByReceiverSent() {
        sender.sendMessage(MessageUtil.component(sender, text(ConfigUtil.langConfig.tradeRequestRepeat)))
    }

    private fun text(value: String?): String {
        return value ?: ""
    }
}