package net.torosamy.safeTrade.trade

import net.torosamy.safeTrade.api.TradeAPI
import net.torosamy.safeTrade.utils.ConfigUtil
import net.torosamy.torosamyCore.api.TorosamyCoreAPI
import net.torosamy.torosamyCore.item.meta.DisplayName
import net.torosamy.torosamyCore.utils.MessageUtil
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.scheduler.BukkitRunnable
import java.util.*

class Trade: BukkitRunnable, InventoryHolder {
    companion object {
        private val senderClickSlots: IntArray = intArrayOf(10, 19, 28, 37, 11, 20, 29, 38, 12, 21, 30, 39)
        private val receiverClickSlots: IntArray = intArrayOf(14, 23, 32, 41, 15, 24, 33, 42, 16, 25, 34, 43)
        private val frameSlots: IntArray = intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 18, 27, 36, 45, 17, 26, 35, 44, 53, 13, 22, 31, 40, 46, 47, 51, 52)
        private const val statusSlot = 49
        private const val senderConfirmSlot = 48
        private const val receiverConfirmSlot = 50
    }

    private val inventory: Inventory

    private var remainSecond = ConfigUtil.mainConfig.continueSecond

    private val sender: Player

    private val receiver: Player

    private val tradeID: String

    private var isComplete: Boolean = false

    private var isSenderConfirm = false

    private var isReceiverConfirm = false

    private val giveToSenderKit = TradeTakeContainer().inventory

    private val giveToReceiverKit = TradeTakeContainer().inventory

    constructor(sender: Player, receiver: Player) {
        this.sender = sender
        this.receiver = receiver
        this.inventory = Bukkit.createInventory(this, 54, MessageUtil.component(ConfigUtil.langConfig.tradeMenuTitle))
        this.tradeID = UUID.randomUUID().toString()

        frameSlots.forEach { this.inventory.setItem(it, ConfigUtil.mainConfig.frameItem) }
        this.inventory.setItem(senderConfirmSlot, ConfigUtil.mainConfig.completePreparationItem)
        this.inventory.setItem(receiverConfirmSlot, ConfigUtil.mainConfig.completePreparationItem)
        this.inventory.setItem(statusSlot, ConfigUtil.mainConfig.tradeStatusWait)
    }

    fun senderToggleConfirm(player: Player, slot: Int): Boolean {
        if (player.name != sender.name) {
            return false
        }
        if (slot != senderConfirmSlot) {
            return false
        }

        this.isSenderConfirm = !this.isSenderConfirm
        if (this.isSenderConfirm) {
            this.inventory.setItem(senderConfirmSlot, ConfigUtil.mainConfig.cancelPreparationItem)
            return true
        }

        this.inventory.setItem(senderConfirmSlot, ConfigUtil.mainConfig.completePreparationItem)
        return true
    }

    fun receiverToggleConfirm(player: Player, slot: Int): Boolean {
        if (player.name != receiver.name) {
            return false
        }
        if (slot != receiverConfirmSlot) {
            return false
        }

        this.isReceiverConfirm = !this.isReceiverConfirm
        if (this.isReceiverConfirm) {
            this.inventory.setItem(receiverConfirmSlot, ConfigUtil.mainConfig.cancelPreparationItem)
            return true
        }

        this.inventory.setItem(receiverConfirmSlot, ConfigUtil.mainConfig.completePreparationItem)
        return true
    }

    fun canClick(player: Player, slot: Int): Boolean {
        if (player.name == receiver.name && receiverClickSlots.contains(slot)) {
            return true
        }

        if (player.name == sender.name && senderClickSlots.contains(slot)) {
            return true
        }

        return false
    }

    private fun updateStatueItem() {
        if (!this.isSenderConfirm || !this.isReceiverConfirm) {
            this.inventory.setItem(statusSlot, ConfigUtil.mainConfig.tradeStatusWait)
            return
        }

        val clone = ConfigUtil.mainConfig.tradeStatusCountdown.clone()

        val displayName = TorosamyCoreAPI.getDisplayName(clone)
            .replace("%duration%", remainSecond.toString())

        DisplayName.getInstance().setValue(null, clone, displayName)
        this.inventory.setItem(statusSlot, clone)
    }

    fun giveBackItem() {
        for (slot in receiverClickSlots) {
            val item = inventory.getItem(slot) ?: continue
            if (item.type == Material.AIR) continue
            this.giveToReceiverKit.addItem(item)
        }

        for (slot in senderClickSlots) {
            val item = inventory.getItem(slot) ?: continue
            if (item.type == Material.AIR) continue
            this.giveToSenderKit.addItem(item)
        }
    }

    fun exchangeItem() {
        for (slot in receiverClickSlots) {
            val item = inventory.getItem(slot) ?: continue
            if (item.type == Material.AIR) continue
            this.giveToSenderKit.addItem(item)
        }

        for (slot in senderClickSlots) {
            val item = inventory.getItem(slot) ?: continue
            if (item.type == Material.AIR) continue
            this.giveToReceiverKit.addItem(item)
        }
    }

    fun openKit() {
        this.sender.openInventory(this.giveToSenderKit)
        this.receiver.openInventory(this.giveToReceiverKit)
    }

    override fun run() {
        updateStatueItem()

        if(this.remainSecond > 0) {
            sender.playSound(sender.location, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f)
            receiver.playSound(receiver.location, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f)
            remainSecond--
            return
        }

        isComplete = true
        TradeAPI.removeTrade(tradeID)
        this.cancel()

        exchangeItem()
        openKit()
    }

    override fun getInventory(): Inventory {
        return inventory
    }

    fun isMember(username: String): Boolean {
        return this.sender.name == username || this.receiver.name == username
    }

    fun isComplete(): Boolean = isComplete

    fun complete() {
        this.isComplete = true
    }

    fun getTradeID(): String = tradeID
}