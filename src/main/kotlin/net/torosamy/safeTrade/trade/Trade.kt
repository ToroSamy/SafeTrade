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
import org.bukkit.inventory.ItemStack
import org.bukkit.scheduler.BukkitRunnable
import java.util.*

class Trade(private val sender: Player, private val receiver: Player) : BukkitRunnable(), InventoryHolder {
    companion object {
        private val senderClickSlots: IntArray = intArrayOf(10, 19, 28, 37, 11, 20, 29, 38, 12, 21, 30, 39)
        private val receiverClickSlots: IntArray = intArrayOf(14, 23, 32, 41, 15, 24, 33, 42, 16, 25, 34, 43)
        private val frameSlots: IntArray = intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 18, 27, 36, 45, 17, 26, 35, 44, 53, 13, 22, 31, 40, 46, 47, 51, 52)
        private const val statusSlot = 49
        private const val senderConfirmSlot = 48
        private const val receiverConfirmSlot = 50
        private const val DEFAULT_CONTINUE_SECOND = 5
    }

    private val inventory: Inventory

    private val tradeID: String = UUID.randomUUID().toString()

    private var remainSecond: Int = ConfigUtil.mainConfig.continueSecond ?: DEFAULT_CONTINUE_SECOND

    private var isSenderConfirm = false

    private var isReceiverConfirm = false

    private var finished = false

    init {
        this.inventory = Bukkit.createInventory(this, 54, MessageUtil.component(ConfigUtil.langConfig.tradeMenuTitle))

        frameSlots.forEach { this.inventory.setItem(it, ConfigUtil.mainConfig.frameItem) }
        this.inventory.setItem(senderConfirmSlot, ConfigUtil.mainConfig.completePreparationItem)
        this.inventory.setItem(receiverConfirmSlot, ConfigUtil.mainConfig.completePreparationItem)
        this.inventory.setItem(statusSlot, ConfigUtil.mainConfig.tradeStatusWait)
    }

    fun openMenu() {
        if (finished) return
        if (sender.isOnline) sender.openInventory(inventory)
        if (receiver.isOnline) receiver.openInventory(inventory)
    }

    fun isConfirmSlot(player: Player, slot: Int): Boolean {
        return (player.name == sender.name && slot == senderConfirmSlot) ||
                (player.name == receiver.name && slot == receiverConfirmSlot)
    }

    fun toggleConfirm(player: Player) {
        if (finished) return

        when (player.name) {
            sender.name -> isSenderConfirm = !isSenderConfirm
            receiver.name -> isReceiverConfirm = !isReceiverConfirm
            else -> return
        }

        updateConfirmItem(player)
        resetCountdown()
    }

    fun resetConfirm(player: Player) {
        val confirmed = when (player.name) {
            sender.name -> isSenderConfirm
            receiver.name -> isReceiverConfirm
            else -> return
        }

        if (!confirmed) return

        if (player.name == sender.name) {
            isSenderConfirm = false
        } else {
            isReceiverConfirm = false
        }

        updateConfirmItem(player)
        resetCountdown()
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

    private fun updateConfirmItem(player: Player) {
        if (player.name == sender.name) {
            this.inventory.setItem(senderConfirmSlot,
                    if (isSenderConfirm) ConfigUtil.mainConfig.cancelPreparationItem else ConfigUtil.mainConfig.completePreparationItem)
            return
        }

        if (player.name == receiver.name) {
            this.inventory.setItem(receiverConfirmSlot,
                    if (isReceiverConfirm) ConfigUtil.mainConfig.cancelPreparationItem else ConfigUtil.mainConfig.completePreparationItem)
        }
    }

    private fun resetCountdown() {
        remainSecond = ConfigUtil.mainConfig.continueSecond ?: DEFAULT_CONTINUE_SECOND
        updateStatusItem()
    }

    private fun updateStatusItem() {
        if (!isSenderConfirm || !isReceiverConfirm) {
            this.inventory.setItem(statusSlot, ConfigUtil.mainConfig.tradeStatusWait)
            return
        }

        val baseItem = ConfigUtil.mainConfig.tradeStatusCountdown ?: return
        val clone = baseItem.clone()

        val displayName = TorosamyCoreAPI.getDisplayName(clone)
            .replace("%duration%", remainSecond.toString())

        DisplayName.getInstance().setValue(null, clone, displayName)
        this.inventory.setItem(statusSlot, clone)
    }

    private fun playTickSound(player: Player) {
        if (player.isOnline) {
            player.playSound(player.location, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f)
        }
    }

    override fun run() {
        if (finished) {
            cancel()
            return
        }

        if (!isSenderConfirm || !isReceiverConfirm) {
            resetCountdown()
            return
        }

        if (remainSecond <= 0) {
            finishTrade()
            return
        }

        updateStatusItem()
        playTickSound(sender)
        playTickSound(receiver)
        remainSecond--
    }

    private fun finishTrade() {
        if (finished) return

        if (hasCursorItem(sender) || hasCursorItem(receiver)) {
            abort()
            return
        }

        finished = true
        cancel()
        TradeAPI.removeTrade(tradeID)

        val senderOffer = drainSlots(senderClickSlots)
        val receiverOffer = drainSlots(receiverClickSlots)

        closeTradeView()
        deliverItems(sender, receiverOffer)
        deliverItems(receiver, senderOffer)
    }

    fun abort() {
        if (finished) return

        finished = true
        cancel()
        TradeAPI.removeTrade(tradeID)

        val senderOffer = drainSlots(senderClickSlots)
        val receiverOffer = drainSlots(receiverClickSlots)

        closeTradeView()
        deliverItems(sender, senderOffer)
        deliverItems(receiver, receiverOffer)
    }

    private fun drainSlots(slots: IntArray): List<ItemStack> {
        val items = ArrayList<ItemStack>()

        for (slot in slots) {
            val item = inventory.getItem(slot) ?: continue
            inventory.setItem(slot, null)

            if (item.type == Material.AIR || item.amount <= 0) continue

            items.add(item.clone())
        }

        return items
    }

    private fun closeTradeView() {
        closeTradeView(sender)
        closeTradeView(receiver)
    }

    private fun closeTradeView(player: Player) {
        if (!player.isOnline) return
        if (player.openInventory.topInventory.holder !== this) return
        player.closeInventory()
    }

    private fun hasCursorItem(player: Player): Boolean {
        if (!player.isOnline) return false

        val cursor: ItemStack? = player.openInventory.cursor
        if (cursor == null) return false

        return cursor.type != Material.AIR && cursor.amount > 0
    }

    private fun deliverItems(player: Player, items: List<ItemStack>) {
        if (items.isEmpty()) return

        if (player.isOnline) {
            val leftovers = player.inventory.addItem(*items.toTypedArray())
            leftovers.values.forEach { player.world.dropItemNaturally(player.location, it) }
            return
        }

        val world = player.location.world
        if (world == null) {
            Bukkit.getLogger().warning("SafeTrade: cannot return items to ${player.name}, world is not loaded")
            return
        }

        items.forEach { world.dropItemNaturally(player.location, it) }
    }

    override fun getInventory(): Inventory {
        return inventory
    }

    fun isMember(username: String): Boolean {
        return this.sender.name == username || this.receiver.name == username
    }

    fun isFinished(): Boolean = finished

    fun getTradeID(): String = tradeID
}