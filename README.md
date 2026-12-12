# SafeTrade

SafeTrade 是一个面向 Paper / Spigot 服务端的安全交易插件。双方把物品放入交易界面，**双方都确认后**才开始倒计时并交换；任何一方关闭界面、退出服务器或插件被卸载，交易都会取消并把物品归还给原主人。

## 功能特点

- 潜行 + 右键玩家即可发起交易，也可以使用命令
- 聊天栏点击按钮即可接受、拒绝或取消请求
- 支持同时向不同玩家发起交易请求
- 支持同时收到多个玩家的交易请求，使用 `/trade accept <玩家>`、`/trade deny <玩家>` 指定要处理的请求
- 支持单独屏蔽某个玩家的交易请求
- 交易期间报价物品受保护，关闭界面或退出不会丢失
- 成交后物品直接放入背包；背包已满时掉落在脚下，避免物品消失

## 环境要求

- 与 TorosamyCore 3.5.0 匹配的 Paper / Spigot 服务端
- Java 25
- [TorosamyCore 3.5.0](https://github.com/ToroSamy/TorosamyCore)
- 可选：PlaceholderAPI（用于在消息中解析 PAPI 占位符）

## 安装

1. 下载 `TorosamyCore` 和 `SafeTrade`。
2. 将两个插件的 jar 放入服务器的 `plugins` 文件夹。
3. 启动服务器，让插件生成默认配置。
4. 按需修改 `plugins/SafeTrade/config.yml`、`lang.yml`。
5. 执行 `/trade reload` 或重启服务器使配置生效。

## 使用方法

### 发起交易

- 默认配置下：**潜行 + 右键**目标玩家。
- 将 `sneak-mode` 设为 `false` 后：直接右键目标玩家。
- 也可以输入 `/trade send <玩家>`。
- 可以对不同玩家同时发送请求，每个请求独立计时、独立接受/拒绝/取消。

### 处理交易请求

收到请求后，可以点击聊天栏中的按钮，也可以手动输入命令：

- 接受某个玩家的请求：`/trade accept <玩家>`
- 拒绝某个玩家的请求：`/trade deny <玩家>`
- 取消自己发往某个玩家的请求：`/trade cancel <玩家>`

> 同时收到多名玩家的请求时，`<玩家>` 填请求发送者的名字，用于指定要接受或拒绝哪一条请求。
>
> 同一玩家也可以同时向多名玩家发起请求；取消时用 `/trade cancel <玩家>` 指定目标。

### 交易流程

1. 双方打开交易界面，各自把物品放入自己一侧的 12 个格子。
2. 点击红色按钮确认，按钮会变成绿色；再次点击可取消确认。
3. 双方都确认后，界面中间开始倒计时（默认 5 秒）。
4. 倒计时期间如果任意一方取消确认或修改报价物品，确认状态和倒计时都会重置。
5. 倒计时结束后完成交换：对方放入的物品会直接进入你的背包，背包满时掉落在脚下。

### 取消与物品返还

以下情况会取消交易，并把双方放入的物品原路返还：

- 任意一方关闭交易界面
- 任意一方退出服务器
- 插件被卸载或服务器关闭
- 倒计时结束时检测到异常状态（例如光标上仍拿着物品）

如果返回物品时背包已满，剩余物品会掉落在玩家脚下。

### 屏蔽玩家

`/trade ignore <玩家>` 可以在“屏蔽”和“解除屏蔽”之间切换。被屏蔽的玩家无法向你发起交易请求，你也无法向对方发起请求。

## 命令与权限

| 命令 | 说明 | 权限 |
| --- | --- | --- |
| `/trade send <玩家>` | 向指定玩家发起交易请求 | `safetrade.send` |
| `/trade accept <玩家>` | 接受指定玩家发来的请求 | `safetrade.accept` |
| `/trade deny <玩家>` | 拒绝指定玩家发来的请求 | `safetrade.deny` |
| `/trade cancel <玩家>` | 取消自己发往指定玩家的请求 | `safetrade.cancel` |
| `/trade ignore <玩家>` | 切换对该玩家的屏蔽 | `safetrade.ignore` |
| `/trade reload` | 重载插件配置 | `safetrade.reload` |

## 配置说明

### config.yml

| 配置项 | 说明 | 默认值 |
| --- | --- | --- |
| `cancel-second` | 交易请求多少秒后自动过期 | `60` |
| `sneak-mode` | 是否要求潜行后才能右键发起交易 | `true` |
| `continue-second` | 双方确认后的倒计时秒数 | `5` |
| `frame-item` | 交易界面边框物品 | 灰色玻璃板 |
| `complete-preparation-item` | 未确认时的按钮物品 | 红色玻璃板 |
| `cancel-preparation-item` | 已确认时的按钮物品 | 绿色玻璃板 |
| `trade-status-wait` | 等待双方确认时中间显示的物品 | 黄色玻璃板 |
| `trade-status-countdown` | 倒计时时中间显示的物品，`%duration%` 会替换为剩余秒数 | 黄色玻璃板 |

### lang.yml

`lang.yml` 包含所有玩家可见的消息和聊天栏点击命令。常用占位符：

- `%player%`：相关玩家名
- `%player_name%`：相关玩家名
- `%sender_name%`：交易请求发送者
- `%receiver_name%`：交易请求接收者
- `%expired%`：请求过期秒数
- `%duration%`：倒计时剩余秒数

> `trade-request-receiver-accept-command` 和 `trade-request-receiver-deny-command` 中的 `%sender_name%` 不能删除，否则聊天栏按钮无法把请求发送者的名字传给命令。

### blacklist.yml

`blacklist.yml` 保存玩家屏蔽名单，由插件自动读写。建议在服务器关闭时再手动编辑。

旧版本的 `black-list.yml` 会在升级后自动迁移为 `blacklist.yml`，无需手动处理。

## 常见问题

**Q：潜行 + 右键玩家没有反应？**

- 确认拥有 `safetrade.send` 权限。
- 确认 `sneak-mode` 配置与你的操作一致。
- 确认使用的是主手右键。
- 确认已安装并启用 TorosamyCore。

**Q：对方收不到我的请求？**

- 对方可能已经屏蔽了你，或正在另一场交易中。
- 对方可能已经离线。
- 重复向同一玩家发送请求会被拦截，需要等待原请求处理或过期。
- 你可以同时向多名玩家发起请求；如果需要撤回其中一条，使用 `/trade cancel <玩家>`。

**Q：物品不见了？**

- 关闭界面或退出服务器时，物品会自动返还；请检查背包。
- 背包已满时，返还或成交的物品会掉落在脚下，请及时拾取。

**Q：点击聊天栏按钮提示命令错误？**

- 请确认 `lang.yml` 中的接受/拒绝命令保留了 `%sender_name%`。
- 请确认插件版本与本文档匹配。

## 开源协议

[GPL-3.0 license](./LICENSE)
