## Dependency
- [TorosamyCore](https://github.com/ToroSamy/TorosamyCore)

## Function
- Quickly initiate a trade request by sneaking and right-clicking a player
- Accept, deny or cancel requests directly from clickable chat messages
- Ignore another player's trade requests to prevent harassment
- Both sides must confirm before the countdown finishes and items are exchanged

## Usage
1. Download [TorosamyCore](https://github.com/ToroSamy/TorosamyCore) as a dependency plugin.
2. Put both plugins into your server's `plugins` folder and start the server.
3. Modify the generated configuration file and restart the server if needed.
4. Depending on `sneak-mode`, sneak and right-click a player to send a trade request.

## Permission
- **Usage:** `/trade reload`
  - **Description:** Reload this plugin
  - **Permission:** `safetrade.reload`
- **Usage:** `/trade send <player>`
  - **Description:** Send a trade request to a player
  - **Permission:** `safetrade.send`
- **Usage:** `/trade cancel`
  - **Description:** Cancel your pending trade request
  - **Permission:** `safetrade.cancel`
- **Usage:** `/trade accept`
  - **Description:** Accept a trade request sent to you
  - **Permission:** `safetrade.accept`
- **Usage:** `/trade deny`
  - **Description:** Deny a trade request sent to you
  - **Permission:** `safetrade.deny`
- **Usage:** `/trade ignore <player>`
  - **Description:** Toggle ignoring a player's trade requests
  - **Permission:** `safetrade.ignore`

## Config

### config.yml
```yml
# Seconds before an unaccepted request expires
cancel-second: 60
# Require the player to sneak before right-clicking
sneak-mode: true
# Countdown in seconds after both sides confirm
continue-second: 5

frame-item:
  material: GRAY_STAINED_GLASS_PANE
  display: "&e装饰线"

complete-preparation-item:
  material: RED_STAINED_GLASS_PANE
  display: "&c点击准备就绪"

cancel-preparation-item:
  material: LIME_STAINED_GLASS_PANE
  display: "&c点击取消就绪"

trade-status-wait:
  material: YELLOW_STAINED_GLASS_PANE
  display: "&e等待双方准备就绪"

trade-status-countdown:
  material: YELLOW_STAINED_GLASS_PANE
  display: "&e完成倒计时 %duration% 秒"
```

### lang.yml
`lang.yml` contains all player-facing messages and clickable chat actions. `%player%`, `%player_name%`, `%receiver_name%`, `%sender_name%`, `%expired%` and `%duration%` are replaced by the plugin.

## Notes
- Offered items belong to their owner until the exchange happens. Closing the trade, quitting the server or disabling the plugin cancels the trade and returns every item to its owner.
- If a player's inventory is full when items are returned or exchanged, the remaining items are dropped at that player's location.

## License

[GPL-3.0 license](./LICENSE)