package net.torosamy.safeTrade.trade

import net.torosamy.safeTrade.SafeTrade
import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.torosamyCore.request.BaseRequest
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.entity.Player

class TradeRequest(sender: Player, receiver: Player) :
    BaseRequest(sender, receiver, ConfigUtil.mainConfig.cancelSecond) {

    override fun onTryToSendSame() {
       sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tradeRequestRepeat))
    }



    override fun onSend() {
        sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeRequestSenderMessage.replace("%expired%", ConfigUtil.mainConfig.cancelSecond.toString())));
        sender.sendMessage(SafeTrade.getComponent(receiver,
                ConfigUtil.langConfig.tradeRequestSenderCancelMessage,
                ConfigUtil.langConfig.tradeRequestSenderCancelHover,
                ConfigUtil.langConfig.tradeRequestSenderCancelCommand
        ));

        receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.tradeRequestReceiverMessage.replace("%expired%", ConfigUtil.mainConfig.cancelSecond.toString())));
        receiver.sendMessage(SafeTrade.getComponent(sender,
            ConfigUtil.langConfig.tradeRequestReceiverAcceptMessage,
                ConfigUtil.langConfig.tradeRequestReceiverAcceptHover,
                ConfigUtil.langConfig.tradeRequestReceiverAcceptCommand
        ));
        receiver.sendMessage(SafeTrade.getComponent(sender,
                ConfigUtil.langConfig.tradeRequestReceiverDenyMessage,
                ConfigUtil.langConfig.tradeRequestReceiverDenyHover,
                ConfigUtil.langConfig.tradeRequestReceiverDenyCommand
        ));
    }

    override fun onAccept() {
        val trade = Trade.startTrade(sender, receiver)
        
        if (trade == null) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isTrading))
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.isTrading))
            return
        }

        trade.openMenu()
    }

    override fun onAutoCancel() {
        if (sender.isOnline) {
            sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.tradeRequestSenderExpired));
        }

        if (receiver.isOnline) {
            receiver.sendMessage(MessageUtil.component(sender, ConfigUtil.langConfig.tradeRequestReceiverExpired));
        }
    }

    override fun onManualCancel() {
        if (sender.isOnline) {
            sender.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tradeRequestSenderCancel.replace("%player_name%", receiver.name)));
        }

        if (receiver.isOnline) {
            receiver.sendMessage(MessageUtil.component(ConfigUtil.langConfig.tradeRequestReceiverCancel.replace("%player_name%", sender.name)));
        }
    }

    override fun onDeny() {
        sender.sendMessage(MessageUtil.component(receiver, ConfigUtil.langConfig.denySuccessSender))
        receiver.sendMessage(MessageUtil.component(sender,ConfigUtil.langConfig.denySuccessReceiver))
    }

    override fun onSendFailedByRepeat() {
        return
    }

    override fun onSendFailedByReceiverSent() {
        return
    }
}