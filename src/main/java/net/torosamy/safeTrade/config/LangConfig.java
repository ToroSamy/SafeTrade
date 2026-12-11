package net.torosamy.safeTrade.config;

import net.torosamy.torosamyCore.config.IConfigManage;


public class LangConfig implements IConfigManage {
    public String tradeRequestNotFound;

    public String tradeReceiverAccept;
    public String tradeSenderAccept;

    public String tradeReceiverDeny;
    public String tradeSenderDeny;

    public String tradeSenderExpired;
    public String tradeReceiverExpired;

    public String tradeSenderCancel;
    public String tradeReceiverCancel;

    public String tradeSenderRequestMessage;
    public String tradeSenderRequestCancelMessage;
    public String tradeSenderRequestCancelHover;
    public String tradeSenderRequestCancelCommand;
    public String tradeReceiverRequestMessage;
    public String tradeReceiverRequestAcceptMessage;
    public String tradeReceiverRequestAcceptHover;
    public String tradeReceiverRequestAcceptCommand;
    public String tradeReceiverRequestDenyMessage;
    public String tradeReceiverRequestDenyHover;
    public String tradeReceiverRequestDenyCommand;

    public String addIgnore;
    public String removeIgnore;
    public String tradeOtherIgnored;
    public String tradeSelfIgnored;

    public String tradeMenuTitle;
    public String isTrading;
    public String selfError;
    public String reloadMessage;
}
