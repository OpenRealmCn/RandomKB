# RandomKB

> **这个仓库不是原创插件。** 它是把原版 RandomKB 的发布 jar 反编译后修改而来的二次开发版，原作者是 `dnsuyz`（Discord `liseg`）。原插件发布页：<https://www.spigotmc.org/resources/randomkb.48891/>
>
> 如果只想用原版插件，请去上面的 SpigotMC 页面下载并支持原作者。本仓库的改动、问题和支持都与原作者无关，不要拿本仓库的问题去打扰他。

RandomKB 是一个替换原版击退的 Spigot PvP 插件。水平、垂直、摩擦等参数都可以写成随机区间，每次命中在区间内取值，同样的对刀不会每次都是同一个击退距离。

当前版本 1.55.6，支持 Minecraft 1.8.8 到 1.19。适用于 Spigot 系服务端（Spigot、Paper），不需要安装其他插件。

## 与原版的关系

| | |
| --- | --- |
| 原插件 | RandomKB，作者 dnsuyz（Discord `liseg`） |
| 原插件地址 | <https://www.spigotmc.org/resources/randomkb.48891/> |
| 本仓库起点 | 原版 1.55.5 的发布 jar，反编译后重建为 Gradle 多模块工程 |
| 本仓库性质 | 未获原作者背书的二次修改，非官方版本 |

仓库里的 Java 源码来自反编译，不是原作者提供的源码。因此代码里保留了混淆后的 NMS 名称和反编译产生的短变量名，这些不是原作者的手写风格，也请不要再批量重命名。

1.55.6 相对原版 1.55.5 的改动：

- 构建方式从 Maven 多模块换成 Gradle 多模块，依赖改为从 CodeMC 拉取，不再用本地 `systemPath` jar。
- 配置读写换成 configurate 对象映射，重写了 `ConfigManager`。
- 命令层目前只保留 `/randomkb reload`。原版的其他 13 个子命令（`sethorkb`、`setverkb`、`setfrictionkb`、`setdistkbfriction`、`distancekb`、`airknockback`、`bettersprint`、`bettersprintstatusreset`、`deltaknockback`、`knockbackresistance`、`donotgobacktooldvelocity`、`usetrigonometryonallkb`、`bettersprintreductiononallkb`）在这份代码里已被删除，目前只能直接改 `config.yml` 再 reload。
- 击退计算本身没有改动：12 个监听器只是把读取 `RandomKB` 静态字段改成读取 `ConfigManager` 里的配置对象，公式、分支和 NMS 调用都保持原样。

如果你发现本仓库的行为和原版不一致，那大概率是本仓库的改动导致的，请提到本仓库的 issue，而不是原插件页面。如果你的服务器依赖那些已被删除的子命令，请使用原版插件。

## 支持的服务端版本

插件启用时读取 `Bukkit.getVersion()`，按大版本号注册对应的 NMS 监听器。每个监听器模块只针对一个服务端版本编译，编译时依赖的服务端 jar 不会打进插件。

| 服务端 | 监听器模块 |
| --- | --- |
| 1.8.8 | `v1_8_R3` |
| 1.9.4 | `v1_9_R2` |
| 1.10.2 | `v1_10_R1` |
| 1.11.2 | `v1_11_R1` |
| 1.12.2 | `v1_12_R1` |
| 1.13.2 | `v1_13_R2` |
| 1.14.4 | `v1_14_R1` |
| 1.15.2 | `v1_15_R1` |
| 1.16.5 | `v1_16_R3` |
| 1.17.1 | `v1_17_R1` |
| 1.18.2 | `v1_18_R2` |
| 1.19 | `v1_19_R1` |

两点限制：

- 只保证表中列出的版本。模块按表里的补丁版本编译，`v1_19_R1` 用的是 1.19 的混淆表，而 1.19.1 起 NMS 成员重新编号，同一个 jar 在 1.19.1 和 1.19.2 上无法正常运行；1.16 只有 1.16.5 对应 `v1_16_R3`，1.16.1 到 1.16.4 不在支持范围内。
- 版本不在分发表里时（比如 1.20），插件仍然打印 `Enabled`，但不会注册监听器，击退保持原版。遇到这种情况先确认服务端版本。

## 安装

> 这是二次开发版。如果你想要原作者发布的版本，去 [SpigotMC 原页面](https://www.spigotmc.org/resources/randomkb.48891/) 下载。两者不要同时装。

1. 把 `randomkb-1.55.6.jar` 放进服务端的 `plugins/` 目录。
2. 重启服务器。首次启动会生成 `plugins/RandomKB/config.yml`。
3. 修改配置后执行 `/randomkb reload`，或者重启服务器。

两个构建产物内容一致，装哪个都行：

- `dist/build/libs/randomkb-1.55.6.jar`
- `build/libs/randomkb-1.55.6.jar`

## 命令与权限

| 命令 | 作用 | 权限节点 |
| --- | --- | --- |
| `/randomkb` | 列出全部子命令 | `randomkb.command` |
| `/randomkb reload` | 重新读取 `config.yml` | `randomkb.command.reload` |

权限节点默认都是 `op`。`randomkb.command.*` 一次授予全部子命令，`randomkb.command` 只管命令列表本身。`plugin.yml` 没有给 `randomkb` 声明根权限，所以能不能执行由子命令节点决定，只给某个玩家 `randomkb.command.reload` 就能让他只用 reload。节点在 `plugin.yml` 里声明过才会对非 OP 玩家生效。

当前版本只有 `reload` 一个子命令，这是相对原版的删减：原版有 14 个子命令用来在线改参数，本仓库只保留了 reload，其余参数直接改 `config.yml`。命令框架在 `core/src/main/java/eu/shifo/pvp/command`。子命令名支持 Tab 补全，补全列表按玩家实际权限过滤。

需要原版那一套在线改参数的子命令，请用 [原版插件](https://www.spigotmc.org/resources/randomkb.48891/)。

## 配置

配置文件是 `plugins/RandomKB/config.yml`，由插件生成，不在 jar 资源里。每次加载都会按 `Config` 类的字段重写整个文件：缺失的键补成默认值，未定义的键和手写注释会被丢弃。改完执行 `/randomkb reload`。

所有区间都是 `*Min` / `*Max` 成对出现，命中时取 `[Min, Max)` 内的随机值；`Min >= Max` 时直接取 `Min`。

### knockback-horizontal

| 键 | 默认值 | 说明 |
| --- | --- | --- |
| `HorizontalMin` / `HorizontalMax` | 0.39 / 0.41 | 基础水平击退强度 |
| `ExtraHorizontalMin` / `ExtraHorizontalMax` | 0.48 / 0.52 | 击退附魔每级的额外水平强度 |
| `KnockbackReduction` | 0.6 | 冲刺状态下水平动量的乘数，作用于被击退的受害者和带击退附魔的攻击者 |

### knockback-vertical

| 键 | 默认值 | 说明 |
| --- | --- | --- |
| `VerticalMin` / `VerticalMax` | 0.39 / 0.41 | 基础垂直击退强度 |
| `AirVerticalMin` / `AirVerticalMax` | 0.0 / 0.0 | 开启 `AirKnockback` 且受害者在空中时替换基础垂直强度 |
| `ExtraVerticalMin` / `ExtraVerticalMax` | 0.095 / 0.105 | 击退附魔每级的额外垂直强度 |
| `DistanceKBFrictionMin` / `DistanceKBFrictionMax` | 3.5 / 4.0 | 按高度差追加垂直速度时的分母，越大追加越少 |
| `EnableDistanceKB` | `false` | 受害者在空中时按双方高度差追加垂直速度 |
| `KnockbackReduction` | 1.0 | 冲刺规则下垂直动量的乘数 |
| `AirKnockback` | `false` | 是否对空中的受害者使用 `AirVertical*` |
| `VerticalLimit` | 0.4 | 垂直速度上限，超出时截断 |

### other

| 键 | 默认值 | 说明 |
| --- | --- | --- |
| `FrictionMin` / `FrictionMax` | 1.9 / 2.1 | 受害者命中前的动量除以该随机值，越大保留的原有速度越少 |
| `BetterSprint` | `false` | 开启后用玩家上一次攻击时的冲刺状态判断其受击时是否算冲刺，并且不再对攻击者做冲刺动量衰减 |
| `KnockbackResistance` | `false` | 按 `1 - 击退抗性属性值` 缩放击退，1.16 起生效 |
| `DeltaKnockback` | `true` | 原版的 delta 叠加步骤；当前实现里算出的差值再叠加回去就是原值，开关不影响实际击退 |
| `BetterSprintStatusReset` | `true` | 冲刺者被击退后清除其冲刺记录 |
| `UseTrigonometryOnAllKB` | `false` | 水平击退改为按攻击者朝向计算，而不是受害者和攻击者的位置差 |
| `BetterSprintReductionOnAllKB` | `false` | 受害者有冲刺记录时，击退附魔的额外击退仍然结算。需要先开启 `BetterSprint` 才会产生冲刺记录 |

### experimental

| 键 | 默认值 | 说明 |
| --- | --- | --- |
| `DoNotGoBackToOldVelocity` | `false` | 发包后不把受害者的服务端动量还原成命中前的值 |

`config.yml` 读取失败时控制台会打印异常。删掉该文件再重启，会按默认值重新生成。

## 它是怎么改击退的

每个 NMS 监听器实现两个事件：

- `EntityDamageByEntityEvent`（MONITOR）：在事件处理链的最后改写受害者的速度。先按 `Friction` 缩小受害者现有动量，再叠加随机水平/垂直击退、击退附魔附加值、距离击退等，然后把 `PacketPlayOutEntityVelocity` 直接发给受害者，最后按 `DoNotGoBackToOldVelocity` 决定是否还原服务端动量。
- `PlayerVelocityEvent`（LOWEST）：拦下服务端原本要发的速度包，用插件算出的速度替换后再触发一次事件，让其他插件看到最终速度。

只有玩家打玩家、事件未被取消、受害者不在受击无敌后半段时才处理；1.10 起还要求没有盾牌格挡减伤。

## 从源码构建

需要 JDK 17 或更新版本，Gradle 由 wrapper 提供（8.14.3）。首次构建需要联网下载 Gradle、Spigot 服务端 jar 和依赖。

```bash
./gradlew build            # 编译全部模块，生成两个插件 jar
./gradlew :dist:fatJar     # 只生成 dist/build/libs/randomkb-1.55.6.jar
./gradlew :jar             # 生成根目录 build/libs/randomkb-1.55.6.jar（会先构建 dist）
./gradlew runServer        # 把 jar 装进 run/，启动 Paper 1.8.8 做手测
```

Windows 上用 `gradlew.bat`。`runServer` 第一次运行会下载 Paper 1.8.8 到 `run/`。

产物是 Java 8 字节码（`options.release = 8`），可以跑在 1.8 服务端的 Java 8 上。仓库没有单元测试，验证方式是启动对应版本的服务端，确认日志里出现：

```text
[RandomKB] Loading RandomKB v1.55.6
[RandomKB] Enabling RandomKB v1.55.6
```

并且生成了 `plugins/RandomKB/config.yml`。

## 项目结构

| 模块 | 内容 |
| --- | --- |
| `core` | 插件基类 `RandomKB`、命令框架、配置类、内置 Jafama |
| `plugin` | 入口 `eu.shifo.pvp.Main`（按版本注册监听器）和 `plugin.yml` |
| `v1_8_R3` 到 `v1_19_R1` | 12 个版本各一个 `KnockbackEvent` 监听器 |
| `dist` | 用 Shadow 把上述模块和 configurate 打成一个插件 jar |

## 改动代码前

- Java 源码是已发布 jar 的反编译结果，混淆名（`entity.D`、`NMS_victim.f(...)`）和短变量名都保留自原版实现，不要批量重命名。
- 12 个监听器的逻辑相同，只有 NMS 调用不同。改击退行为要同步改 12 份，并按对应版本的 API 调整。
- 版本分发表在 `plugin/src/main/java/eu/shifo/pvp/Main.java`。`settings.gradle` 的模块列表和 `build.gradle` 的 `nmsSpigotVersions` 必须与它保持一致。
- `:dist` 用 Shadow 只做一件事：把 configurate 和 snakeyaml relocate 到 `eu.shifo.pvp.lib.*`。1.8 服务端自带旧版 snakeyaml，不 relocate 会报 `NoSuchMethodError`。
- 更细的约束写在仓库根目录的 [CLAUDE.md](CLAUDE.md)，包括构建产物接线、配置写入方式和各版本 NMS 差异表。
