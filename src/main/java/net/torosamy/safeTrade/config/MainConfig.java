package net.torosamy.safeTrade.config;

import net.torosamy.torosamyCore.config.IConfigManage;
import org.bukkit.inventory.ItemStack;

public class MainConfig implements IConfigManage {
    public Integer cancelSecond;

    public Boolean sneakMode;

    public Integer continueSecond;

    public ItemStack frameItem;
    public ItemStack completePreparationItem;
    public ItemStack cancelPreparationItem;
    public ItemStack tradeStatusWait;
    public ItemStack tradeStatusCountdown;
}
