<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmHubPvP: fighting in the lobby, when players choose" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-hub-pvp/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-hub-pvp%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-hub-pvp/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-hub-pvp/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmHubPvP** lets players fight in the lobby when they choose to. A player turns PvP on with the sword in their
hotbar or `/pvp`; after a short countdown their own items are stored safely and they get the kit. Turning PvP off
takes longer, a hit marks both players for a while, and kills are counted on boards. The kit and every line a
player reads are plain files, in seven languages.

One jar, nothing else required.

**[Download](https://github.com/UXPLIMA/uxm-hub-pvp/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmhubpvp)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-hub-pvp/issues)**

## What it does

### Opt in, gear up

<img src="docs/images/fight.jpg" alt="A player in the lobby with the kit's diamond sword facing another fighter in iron armour with a shield" width="100%">

The toggle item sits in hotbar slot 2. A countdown that stops if the player walks away turns PvP on, and only then
does the kit replace their items. With the shipped settings a hit counts only when both players have PvP on, so
nobody is attacked who did not ask for it.

### Nothing is lost

A player's own items are written to the database before the kit is handed out. Turning off, dying, disconnecting
and a server stop all give them back, and a crash leaves them waiting for the next join.

### No running from a fight

Each hit marks both players for ten seconds. A marked player may type only the commands you allow, and turning PvP
off takes a longer countdown during which they still count as fighting.

### Counted

A kill adds to the killer's kills and streak and pays a reward; the best streak is kept. `/pvp stats` shows a
record and `/pvp top` the boards for all time, this month, this week and today. Minigame arenas named through
PlaceholderAPI are left to their own plugin.

## Install

Download `uxmHubPvP-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-hub-pvp/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` and start the server. Paper or Folia 26.2 or later, Java 25.
More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmhubpvp).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
