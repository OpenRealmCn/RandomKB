# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this project is

**RandomKB 1.55.6** — a Spigot PvP plugin that replaces vanilla knockback with configurable, randomized knockback.
Originally a Maven multi-module build; migrated to **Gradle multi-project** (this layout).

**This is not the original plugin.** It is a decompiled and modified build of RandomKB by `dnsuyz` (Discord `liseg`),
published at <https://www.spigotmc.org/resources/randomkb.48891/>. The upstream release is 1.55.5; this repo starts from
that jar. Do not present this repository as the original work, and do not send this repo's issues upstream. The README
carries the attribution users see; keep it accurate if the fork's relationship to upstream changes.

The Java sources are **decompiler output** from the released jar, not hand-written code. Do not "clean up" what look
like style artifacts — they are faithful to the shipped behavior:

- Obfuscated NMS names (`entity.D`, `NMS_victim.f(...)`, `attacker.getMot()`), `flag`/`i`/`d0`/`d1` locals, `byte b`
  locals, and the redundant `protected final Plugin plugin = this` field in `RandomKB`.
- `RandomKB.java` had a decompilation defect: `byte b` was re-declared in each `switch` branch (illegal — same scope).
  It is now declared once at the top of `onCommand`. Keep it that way.

## Build

Requires **JDK 17+** (Gradle 8.14's own minimum). The build emits Java 8 bytecode via `options.release = 8`, so JDK 8
cannot run it — `--release` does not exist there.

```bash
./gradlew build            # compile all modules + produce both plugin jars
./gradlew :jar             # just the root plugin jar
./gradlew :dist:fatJar     # just the :dist fat jar
./gradlew runServer        # write build/libs jar into run/, boot Paper 1.8.8
```

Artifacts (entry-for-entry identical):

- `dist/build/libs/randomkb-1.55.6.jar` — produced by `:dist:fatJar`.
- `build/libs/randomkb-1.55.6.jar` — the root `jar` task, which unpacks the fat jar. **This is the one `runServer`
  installs**, because the `xyz.jpenilla.run-paper` plugin is applied to the root project and resolves the plugin jar via
  that project's `jar` task. With no sources at the root, the default `jar` used to emit a 261-byte empty archive and
  the server died with `Invalid plugin.yml: Jar does not contain plugin.yml`; the root `jar` task is now configured to
  carry the real plugin. Keep that wiring if you touch the root build file — and note it must not introduce extra tasks.

`runServer` (from `run-paper`) is the only way to exercise the plugin end-to-end here: it downloads Paper 1.8.8 to
`run/`, installs `build/libs`, and boots it. LuckPerms is downloaded alongside so the permission nodes can be tested
with a real non-op player.

There are no tests (`test NO-SOURCE` in every module) and nothing to lint. Verification means loading the jar on a
matching Spigot server:

```
[INFO]: [RandomKB] Loading RandomKB v1.55.6
[INFO]: [RandomKB] Enabling RandomKB v1.55.6
```

and `plugins/RandomKB/config.yml` appearing after first boot. Note the listener only registers when
`Bukkit.getVersion()` matches — a mismatched server reports "Enabled" with no knockback behavior, so check for the
absence of stack traces rather than the enable message alone.

### Module map

| Module                              | Contents                                                                                                                                   |
|-------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------|
| `core`                              | `eu.shifo.pvp.RandomKB` (plugin base, config, static state) + `eu.shifo.pvp.command.*` command layer + vendored `lib.net.jafama` fast-math |
| `plugin`                            | `VersionManager.Main` (the `main:` class) + `plugin.yml` resource                                                                          |
| `v1_8_R3` … `v1_19_R1` (12 modules) | one `KnockbackEvent` listener per NMS revision                                                                                             |
| `dist`                              | merges everything into the plugin jar                                                                                                      |

`settings.gradle` and the `ext.nmsSpigotVersions` map in `build.gradle` must stay in sync with the `Bukkit.getVersion()`
dispatch branches in `VersionManager.Main`.

### Dependency strategy

- Spigot artifacts come from **CodeMC** (`https://repo.codemc.io/repository/nms/`), which mirrors the plain
  Spigot-mapped server jars plus `spigot-api`. The original POMs used `systemPath` jars from `D:/SpigotList/...`; these
  are gone and are not needed.
- Each NMS module gets `compileOnly("org.spigotmc:spigot:<its version>")` with `transitive = false` (the server POM
  pulls jline/log4j/oshi/authlib that nothing uses).
- Server jars are `compileOnly` and never shade into the jar. `spigot-api` is fixed at `1.19.2` because the Bukkit API
  calls used are stable across all supported versions.
- `options.release = 8` for every module — output must run on 1.8-era servers. `core`'s Jafama `StrictFastMath`
  constructor had `strictfp` stripped: it is meaningless on JDK 17+ and fails to compile there; all method-level
  `strictfp` remain.
- `:dist` applies `com.gradleup.shadow` (version pinned in `settings.gradle`'s `pluginManagement`) instead of a plain
  `Jar` task, solely for relocation of configurate/snakeyaml — see the configuration section below. `runServer` must
  stay on the root `jar` task (an empty root jar makes the server reject the plugin), so Shadow is applied to `:dist`
  only, never to the root project.

### Version mapping is intentional, not a typo

`v1_19_R1` compiles against **1.19.0** (`1.19-R0.1-SNAPSHOT`), not 1.19.2. The decompiled listener uses the 1.19.0
obfuscation mapping where `Entity.de()` returns the motion vector and `EntityPlayer.b` is the `PlayerConnection`. In
1.19.1+ every member was renumbered (`de()` becomes an int block coordinate, motion becomes `dd()`), so compiling
against 1.19.2 fails outright and would break 1.19.0 servers. If you retarget this module, the listener's NMS calls must
be rewritten, not just the dependency version.

## Architecture

Three layers, all static:

1. **`RandomKB`** (`core`) — holds 27 `private static` config values with 19 static getters and matching setters.
   `callRandomKB()` → `ConfigManager.load()` + `config()` (reads every field through the manager) + builds the
   `CommandManager` and attaches it as the `PluginCommand` tab completer; `reloadConfiguration()` re-runs the manager
   and `config()`. `onCommand`/`onTabComplete` just delegate to the `CommandManager`. `randomization(min, max)` returns
   `min` when `min >= max`, else uniform in `[min, max)`.

2. **`VersionManager.Main`** (`plugin`) — extends `RandomKB`; in `onEnable()` picks a listener by substring-matching
   `Bukkit.getVersion()` (`"1.8"` … `"1.19"`). **No fallback branch** — an unrecognized version loads with no listener
   registered.

3. **`vN_Rx.KnockbackEvent`** (12 modules) — self-contained listeners, the only layer touching NMS.

### Command layer (`core/.../command`)

`/randomkb` has exactly one primary command with 14 secondary commands, one class each in `eu.shifo.pvp.command.impl`:

- **`CommandManager`** — holds the ordered `SubCommand` list, dispatches by name (case-insensitive, aliases supported),
  and produces the legacy help text in `usage()`. **Registration order is load-bearing**: `usage()` reproduces the
  original single-method listing byte-for-byte, so do not reorder the `register(...)` calls. It also routes tab
  completion: args.length == 1 completes secondary names; otherwise it delegates to the matching subcommand.
- **`SubCommand`** — abstract base: `name()`, `usage()`, `execute()`, `complete()`, plus `permission()` (defaults to
  `randomkb.command.<name>`).
- **`SimpleToggleCommand`** — shared base for the eight `<enable|disable>` commands; subclasses supply `persist()`
  (config key), `apply()` (the `RandomKB` setter) and the message text.
- **`RangeCommand`** — shared base for the numeric commands; `completeNumber()` suggests each slot's *current* value.
- **`DistanceKbCommand`** — a toggle that deliberately does **not** error on an unrecognized value. The original only
  flipped the flag for `enable`/`disable` and always reported the resulting state, so `/randomkb distancekb foo` prints
  "disabled". Preserve that quirk.

Two behaviors to keep when editing commands: `execute()` returns `false` on the success path for most commands
(mirroring the original, which called `sender.sendMessage` and fell through to `return false`), and
`SimpleToggleCommand`-style handlers use exact-arity checks (`args.length > N || args.length < N`) rather than minimum
checks. Note that `setTabCompleter` lives on `org.bukkit.command.PluginCommand`, not `Command` — `getCommand(...)` must
be assigned to `PluginCommand`.

All numeric slots and toggles are tab-completable; the numeric commands suggest the current configured value for the
slot being typed, so there is no hard-coded list of magic numbers to maintain. Extra args beyond a command's arity
complete to an empty list.

#### Permissions

Every subcommand has its own node, `randomkb.command.<name>`, all declared in `plugin.yml` with `default: op`, plus a
`randomkb.command` root and a `randomkb.command.*` wildcard whose children are all 14 nodes. Declaring them matters:
Bukkit's `PermissibleBase.hasPermission` falls back to `Permission.DEFAULT_PERMISSION` (= `OP`) only for *registered*
nodes, so an undeclared node would refuse `randomkb.command.*` grants to non-ops. `plugin.yml` deliberately has **no**
`permission:` on the `randomkb` command — declaring one makes Bukkit reject non-ops before `CommandManager` runs,
defeating per-node grants. The root node only gates the bare command listing; tab completion and execution each check
the specific node, so a user granted `randomkb.command.reload` sees and runs only `reload`.

### Knockback pipeline

Every listener implements the same two-event design:

- **`onEntityDamageByEntityEvent` (MONITOR)** — the real work. Aborts on non-player victim/attacker, cancelled event,
  `DamageModifier.BLOCKING != 0` (1.10+, see the drift table), and `noDamageTicks > maxNoDamageTicks / 2`. Then: record
  attacker sprint into `SprintMap` (only used when `BetterSprint` on) → compute attacker−victim delta `(d0, d1, d2)`,
  seeding degenerate horizontal distance with `(FastMath.random() - FastMath.random()) * 0.01` → divide victim motion by
  randomized `Friction` → apply randomized horizontal push (`* resistanceScale` on 1.16+ when `KnockbackResistance` on)
  plus `d3` distance-KB and randomized vertical, clamped to `VerticalLimit` → optional `DeltaKnockback` transform →
  extra knockback `i` = Knockback enchant (+1 if sprinting), gated by a `conditionB` bitmask (256 = victim sprint
  status, 512 = `BetterSprintReductionOnAllKB`), applying extra push, attacker reduction, and sprint clear → victim's
  own sprint reduction, optionally resetting status → send `PacketPlayOutEntityVelocity` → restore pre-hit motion unless
  `experimental.DoNotGoBackToOldVelocity`.
- **`onPlayerVelocityEvent` (LOWEST)** — suppresses and re-fires the server's velocity event so other plugins observe
  the plugin's final velocity.

`config.yml` key groups: `knockback-horizontal.*`, `knockback-vertical.*`, `other.*`, `experimental.*`, plus a top-level
`language`. Permissions are per-subcommand (`randomkb.command.<name>`, `default: op`); see the command layer above.

### Configuration (`core/.../config`)

`config.yml` is **generated by the plugin**, not a Bukkit resource — there is no `config.yml` in
`plugin/src/main/resources` and nothing calls `saveDefaultConfig()`/`getConfig()`. Three classes own it:

- **`ConfigSchema`** — the single source of truth. Every key is an `Entry` carrying its default and a comment in each
  language. Adding a setting means adding an `Entry` here and nothing else: the file writer derives keys, defaults and
  documentation from it, and `ConfigManager.getDouble/getBoolean` take their fallbacks from it too.
- **`Language`** — `CHINESE` (`zh_cn`) / `ENGLISH` (`en_us`). `parse()` accepts `zh`, `cn`, `chinese`, `en`, `english`,
  `en-US`, etc., and falls back to English so a typo can never break startup. The default is **system locale**:
  `resolve()` treats `auto` (and a missing/empty value) as `systemDefault()`, which reads `Locale.getDefault()` — any
  `zh` locale (including `zh_TW`) yields Chinese, everything else English. Because only those two languages ship,
  unsupported locales (Japanese, German, …) get English rather than an error.
- **`ConfigManager`** — reads through configurate; writes by rendering the schema.

Comments are written for a reader with no server experience: what the number does, which direction strengthens
knockback, the safe range, and what breaks if it is wrong. Both languages say the same things — when you change a
comment, change both.

**Why reading and writing use different code paths.** `org.spongepowered:configurate-yaml` parses comments but its
dumper never emits them — verified against 4.1.2 and 4.2.0, whose serializers contain no comment handling at all. So
`ConfigManager` renders the file itself from the schema, then re-loads it through configurate to prove it parses before
use. Consequences:

- Comments cannot go stale, and every key is always present.
- Values already in memory (set by a command) win over the file, so `set()` does not undo itself.
- Unknown keys a user added are preserved into a trailing section rather than dropped. They are written **unindented, at
  column 0**, and owned keys (`ConfigSchema` keys plus `language`) are filtered out of the unknown map on every rewrite.
  Both details matter: an indented block placed after the last section parses as `<lastSection>.foo`, and forgetting to
  exclude `language` (which `ConfigManager` manages but `ConfigSchema` does not) made every restart append another
  `language: "auto"` line — a self-growing file. `removeOwned()` also drops `*.language` so a file corrupted by that bug
  repairs itself. Values must be written as `key: value`; a bare `key` line is invalid YAML and broke startup on the
  second launch.
- `language` is read from the file before regenerating, so switching it and reloading rewrites the comments without
  touching values. `auto` is written back as `auto` (never resolved to a concrete code), so the file keeps following the
  machine's locale on later startups; an explicit `zh_cn`/`en_us` is kept as written and overrides the locale. A
  command's `set()` also preserves whichever form was there.

**Dependency constraints.** configurate is pinned to **4.1.x**: 4.2.0+ is Java 9 bytecode and cannot be compiled under
`options.release = 8`. Independently, 1.8.x servers bundle their own `org.yaml.snakeyaml`, and Bukkit's
`PluginClassLoader` delegates `org.yaml.*` to the server, so an unrelocated snakeyaml 1.28 loses to the server's copy at
runtime (`NoSuchMethodError: ParserImpl.<init>(Scanner)`). `:dist` therefore uses the Shadow plugin purely to
**relocate** the YAML stack into `eu.shifo.pvp.lib.*`. If you add a config library, expect the same problem and relocate
it too.

### Per-version NMS drift

Listeners differ only where NMS/CraftBukkit changed. The boundaries are **not** the obvious ones — the real groups are
1.8–1.10, 1.11–1.13, 1.14–1.16, 1.17, 1.18, 1.19. When porting a fix, apply it to all twelve and adjust per this table:

| Version(s) | Velocity-changed flag    | Motion access                     | Extra-push call                        | Velocity packet                    |
|------------|--------------------------|-----------------------------------|----------------------------------------|------------------------------------|
| 1.8–1.10   | `entity.velocityChanged` | `entity.motX/motY/motZ` fields    | `victim.g(...)`                        | `playerConnection.sendPacket(...)` |
| 1.11–1.13  | `entity.velocityChanged` | `motX/motY/motZ` fields           | `victim.f(...)`                        | `playerConnection.sendPacket(...)` |
| 1.14–1.16  | `entity.velocityChanged` | `setMot`/`getMot` + `CraftVector` | `NMS_victim.setMot(getMot().add(...))` | `playerConnection.sendPacket(...)` |
| 1.17       | `entity.C`               | `setMot`/`getMot`                 | `NMS_victim.setMot(getMot().add(...))` | `NMS_victim.b.sendPacket(...)`     |
| 1.18       | `entity.D`               | `NMS_victim.da()`                 | `NMS_victim.g(NMS_victim.da().b(...))` | `NMS_victim.b.a(...)`              |
| 1.19       | `entity.D`               | `NMS_victim.de()`                 | `NMS_victim.f(NMS_victim.de().b(...))` | `NMS_victim.b.a(...)`              |

Secondary axes, which cut across the table above:

- **Player handle**: 1.8–1.13 keep `EntityPlayer victim = ((CraftPlayer)p).getHandle()`. 1.14+ keep the Bukkit `Player`
  and separately derive `NMS_victim`/`NMS_attacker`.
- **`BLOCKING` guard** (`event.getDamage(DamageModifier.BLOCKING) != 0`) appears from **1.10**, not 1.13.
- **`resistanceScale`** (knockback-resistance attribute) appears from **1.16**.
- **Yaw source**: 1.8–1.13 use the NMS field `attacker.yaw`; 1.14+ use Bukkit `attacker.getEyeLocation().getYaw()`.

Note the `g`→`f` rename happens twice: on the Bukkit handle at **1.11** (`victim.g` → `victim.f`) and on the NMS handle
at **1.19** (`NMS_victim.g` → `NMS_victim.f`). 1.18 sits in between and uses `NMS_victim.g`. Do not assume 1.18 and 1.19
share an NMS API — every method name in that pair differs (`da`/`de`, `g`/`f`, and the packet send).

Preserve unless explicitly told otherwise: `v1_14_R1` computes `d0` from **`getLocation().getZ()`** (both the initial
delta and the degenerate-distance loop condition) where every other version uses `getX()` — a real 1.14-only
behavior/bug, and the single most likely thing to get "fixed" by mistake during a refactor.

## Vendored Jafama

`core/src/main/java/lib/net/jafama/` is Jafama 2.3.2 (`FastMath.random()`, `sqrt`, `min` used by the knockback math).
Treat as third-party: do not edit it to change plugin behavior.
