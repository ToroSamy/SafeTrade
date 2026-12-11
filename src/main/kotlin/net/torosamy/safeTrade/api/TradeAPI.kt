package net.torosamy.safeTrade.api

import net.torosamy.safeTrade.SafeTrade
import net.torosamy.safeTrade.trade.Trade
import net.torosamy.torosamyCore.config.ConfigFile
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player

object TradeAPI {
    private val blackList = HashMap<String, HashSet<String>>()

    private val trades = HashMap<String, Trade>()

    fun startTrade(sender: Player, receiver: Player): Trade? {
        if (isTrading(sender.name) || isTrading(receiver.name)) {
            return null
        }

        val trade = Trade(sender, receiver)
        trades[trade.getTradeID()] = trade
        trade.runTaskTimer(SafeTrade.getPlugin(), 0L, 20L)
        return trade
    }

    fun getTrade(tradeID: String) : Trade? {
        return trades[tradeID]
    }

    fun getTrade(user: Player): Trade? {
        for (trade in trades.values) {
            if (trade.isMember(user.name)) {
                return trade
            }
        }
        return null
    }

    fun isTrading(username: String): Boolean {
        for (trade in trades.values) {
            if (trade.isMember(username)) {
                return true
            }
        }
        return false
    }

    fun removeTrade(tradeID: String): Boolean {
        val remove = trades.remove(tradeID)
        return remove != null
    }

    fun removeTrade(player: Player): Boolean {
        return trades.values.removeIf {
            it.isMember(player.name)
        }
    }

    fun isIgnored(userName: String, targetName: String): Boolean {
        val list = blackList[userName] ?: return false
        
        return list.contains(targetName)
    }
    
    fun updateIgnore(userName: String, targetName: String): Boolean {
        val ignoreSet = blackList.getOrPut(userName) { HashSet() }

        if (ignoreSet.contains(targetName)) {
            ignoreSet.remove(targetName)
            return false
        }

        ignoreSet.add(targetName)
        return true
    }

    fun saveFile() {
        val config = YamlConfiguration()
        blackList.forEach{
            config.set(it.key, it.value.toList())
        }

        config.save(ConfigFile(SafeTrade.getPlugin(), "blacklist.yml").getFile(false))
    }

    fun loadFile() {
        blackList.clear()
        val config = ConfigFile(SafeTrade.getPlugin(), "blacklist.yml").config

        config.getKeys(false).forEach {
            blackList[it] = HashSet(config.getStringList(it))
        }
    }
}