# Mining Profit Tracker

A Fabric client mod for Hypixel SkyBlock (Minecraft 26.1.2) that watches your
sacks and coin purse live while you mine, prices the gains against the
Bazaar, and shows your coins/hour on the HUD.

It does **not** read your inventory/screen contents to guess at drops — it
polls Hypixel's own player API for your actual sack counts and coin purse, so
the numbers reflect what Hypixel's servers say you actually have.

## Features

- Live HUD panel: session profit, coins/hour, and your top 4 earning items
  this session, drawn just above the chat box.
- Polls the public Bazaar API (no key needed) every 5 minutes for prices.
- Polls your SkyBlock profile (needs your own Hypixel API key) every 60
  seconds for sack counts and coin purse, and turns the deltas into coins.
- Toggle instant-sell vs. sell-order pricing.
- Everything is a client command — no config screen to fight with.

## Requirements

- Minecraft **26.1.2**, [Fabric Loader](https://fabricmc.net/use/) `>=0.19.3`
- [Fabric API](https://modrinth.com/mod/fabric-api) `0.155.2+26.1.2` (or newer for 26.1.2)
- Java 25 (bundled with modern Minecraft installs)
- A personal Hypixel API key from <https://developer.hypixel.net> (free,
  takes a minute — the old in-game `/api new` command was retired)

## Building

```sh
./gradlew build
```

The mod jar lands in `build/libs/miningprofittracker-1.0.0.jar`. Drop it and
a matching Fabric API jar into your `.minecraft/mods` folder.

## Using it in-game

1. **Enable API access on your profile.** In-game, open the SkyBlock menu →
   your head icon / profile settings → **API Settings**, and turn on
   **Inventory API** and **Sacks** (naming varies slightly by client). This
   is a per-player, per-profile opt-in on Hypixel's side — without it, the
   public API silently omits your sack data and the mod has nothing to read,
   even though everything else looks like it's working.
2. Get an API key from <https://developer.hypixel.net> and run:
   ```
   /miningprofit apikey YOUR-KEY-HERE
   ```
3. Join your SkyBlock profile, get to your mining spot, then run:
   ```
   /miningprofit start
   ```
4. The HUD panel appears above chat and shows elapsed session time. Give it
   past the first ~60-second poll — the very first reading only sets the
   baseline, so `+0` for the first cycle is expected. If it says **"Hypixel
   sent no sack data"**, that's step 1 above not being enabled yet.
5. When you're done:
   ```
   /miningprofit stop
   ```

### Commands

| Command | Effect |
| --- | --- |
| `/miningprofit start` | Begin a new tracking session |
| `/miningprofit stop` | Pause tracking (keeps the totals on screen) |
| `/miningprofit reset` | Zero out the current session |
| `/miningprofit status` | Print profit so far to chat |
| `/miningprofit hud on\|off` | Toggle the HUD panel |
| `/miningprofit sell instant\|order` | Price gains at instant-sell or sell-order rates |
| `/miningprofit apikey <key>` | Save your Hypixel API key |

There's also an unbound keybind (`key.miningprofittracker.toggle_hud`) you
can assign in **Options → Controls → Key Binds** to toggle the HUD without
typing a command.

## How the numbers are computed

Every 60 seconds the mod asks Hypixel for your active profile's
`sacks_counts` and coin purse. It compares that against the previous reading:
any sack item that went up gets multiplied by its current Bazaar price
(instant-sell or sell-order, your choice) and added to the session total.
Coin purse changes are tracked separately so you can see actual realized
coins alongside the "value gained" estimate.

Three things worth knowing:

- **API Settings must be enabled in-game** (see step 1 above) or Hypixel
  won't send sack data at all. The HUD will say "Hypixel sent no sack data"
  if this is the problem.
- **Hypixel's profile data lags a little.** It's not instant, so very short
  sessions (under a minute or two) won't show much — give it a few polling
  cycles.
- **Only items in the mining allowlist count.** See
  `src/client/java/com/miningprofittracker/data/MiningItems.java` for the
  full list: ores, their enchanted (160x) forms, Dwarven/Glacite metals and
  their enchanted forms, all five Crystal Hollows gemstone tiers (Rough
  through Perfect) for every gem type, Glacite Mineshaft loot, and fossils.
  Edit that file and rebuild if you want
  to track something else.

## A note on accuracy

Hypixel doesn't publish a formal schema for the SkyBlock profile response,
so the sack/purse field lookups in
`src/client/java/com/miningprofittracker/api/HypixelProfileClient.java` are
based on the field names (`currencies.coin_purse`, `sacks_counts`) that have
been stable for years, with a couple of older fallbacks. This mod was built
and compiled against the real Minecraft 26.1.2 client and Fabric API jars,
but the Hypixel-specific parts couldn't be tested against a live SkyBlock
session in this environment. If the HUD shows a parsing error, check
`/miningprofit status` and the game log — and if Hypixel has changed a field
name, that file is the only place you should need to fix it.
