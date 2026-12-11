package net.torosamy.safeTrade.api

import net.torosamy.safeTrade.SafeTrade
import net.torosamy.safeTrade.trade.Trade
import net.torosamy.torosamyCore.config.ConfigFile
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import java.io.File
import java.io.IOException

object TradeAPI {
    private const val BLACKLIST_FILE = "blacklist.yml"
    private const val LEGACY_BLACKLIST_FILE = "black-list.yml"

    private val blackList = HashMap<String, HashSet<String>>()

    private val trades = HashMap<String, Trade>()

    fun startTrade(sender: Player, receiver: Player): Trade? {
        if (!sender.isOnline || !receiver.isOnline) {
            return null
        }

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
        val trade = getTrade(player) ?: return false

        trade.abort()
        return true
    }

    fun abortAllTrades() {
        trades.values.toList().forEach { it.abort() }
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

        config.save(ConfigFile(SafeTrade.getPlugin(), BLACKLIST_FILE).getFile(false))
    }

    fun loadFile() {
        migrateLegacyBlacklist()
        blackList.clear()
        val config = ConfigFile(SafeTrade.getPlugin(), BLACKLIST_FILE).config

        config.getKeys(false).forEach {
            blackList[it] = HashSet(config.getStringList(it))
        }
    }

    private fun migrateLegacyBlacklist() {
        val dataFolder = SafeTrade.getPlugin().dataFolder
        val file = File(dataFolder, BLACKLIST_FILE)
        val legacyFile = File(dataFolder, LEGACY_BLACKLIST_FILE)

        if (file.exists() || !legacyFile.exists()) return

        try {
            legacyFile.copyTo(file, overwrite = false)
        } catch (exception: IOException) {
            SafeTrade.getPlugin().logger.warning("SafeTrade: failed to migrate $LEGACY_BLACKLIST_FILE to $BLACKLIST_FILE")
        }
    }
}