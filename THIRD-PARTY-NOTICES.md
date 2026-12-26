# Third-party notices

Retro Handhelds itself is MIT licensed ([LICENSE](LICENSE)). The mod jar also contains the unmodified
third-party software below, each under its own license. The license texts are in [licenses](licenses).

## Emulator cores

Libretro cores, as `natives/<platform>/<file>_libretro.*` for Windows x64, Linux x64, macOS arm64 and
macOS x64. All were built by the [libretro buildbot](https://buildbot.libretro.com/nightly/); each version
links to the exact source code it was built from.

| Core | Plays | File | Version and source | Built | Authors | License |
|---|---|---|---|---|---|---|
| mGBA | GBA, Game Boy and Game Boy Color | `mgba` | [0.11-212-7a12d6d](https://github.com/mgba-emu/mgba/tree/7a12d6d4b9acb14c0ae62c9166b6a2f3d08007f6) | 2026-10-16 | Vicki Pfau and contributors | [MPL-2.0](licenses/MPL-2.0.txt) |
| FCEUmm | NES | `fceumm` | [FCEUmm (SVN) ac0d00a](https://github.com/libretro/libretro-fceumm/tree/ac0d00a7fc01166f84c7bac01d1084ebfd2b865e) | 2026-10-17 | the FCE Ultra, FCEUmm and libretro teams | [GPL-2.0](licenses/GPL-2.0.txt) |
| Mesen-S | SNES | `mesen-s` | [Mesen-S 0.4.0](https://github.com/libretro/Mesen-S/tree/9e4fdeb9b336470bc96beb8765b2e79c86a2da1e) | 2026-10-18 | Sour and contributors | [GPL-3.0](licenses/GPL-3.0.txt) |
| BlastEm | Genesis / Mega Drive | `blastem` | [BlastEm 1.0.1-pre](https://github.com/libretro/blastem/tree/ab743653ed110eeb7b1fe64d00cc5f9279c2bfec) | 2026-10-18 | Michael Pavone and contributors | [GPL-3.0](licenses/GPL-3.0.txt) |
| Gearsystem | Master System and Game Gear | `gearsystem` | [Gearsystem 3.9.22-20-g190873a](https://github.com/drhelius/Gearsystem/tree/190873a34c3f4d239cadf11c3ce87688bec24b40) | 2026-10-18 | Ignacio Sanchez Gines and contributors | [GPL-3.0](licenses/GPL-3.0.txt) |
| PCSX ReARMed | PlayStation | `pcsx_rearmed` | [PCSX-ReARMed r26 c881679](https://github.com/libretro/pcsx_rearmed/tree/c8816799b50388e61cfe237fe2cdbb7d8175f20a) | 2026-10-22 | the PCSX, PCSX-Reloaded and PCSX ReARMed teams | [GPL-2.0](licenses/GPL-2.0.txt) |
| DeSmuME | Nintendo DS | `desmume` | [DeSmuME git 95b4d79](https://github.com/libretro/desmume/tree/95b4d798731caa809125b6c3c11d17cc332ff6ef) | 2026-10-22 | the DeSmuME team | [GPL-2.0](licenses/GPL-2.0.txt) |
| Beetle PCE Fast | PC Engine / TurboGrafx-16 | `mednafen_pce_fast` | [Beetle PCE Fast v1.31.0.0](https://github.com/libretro/beetle-pce-fast-libretro/tree/3f946f277aef3aa99a95551618bbcd1dd2bda0d9) | 2026-10-22 | the Mednafen team and libretro contributors | [GPL-2.0](licenses/GPL-2.0.txt) |
| Beetle NeoPop | Neo Geo Pocket / Color | `mednafen_ngp` | [Beetle NeoPop v1.29.0.0 a50d5ac](https://github.com/libretro/beetle-ngp-libretro/tree/a50d5ac288a81f2104ddf43195a4efdd15c72227) | 2026-10-22 | the NeoPop and Mednafen teams and libretro contributors | [GPL-2.0](licenses/GPL-2.0.txt) |
| Beetle WonderSwan | WonderSwan / Color | `mednafen_wswan` | [Beetle WonderSwan v0.9.35.1 4b01295](https://github.com/libretro/beetle-wswan-libretro/tree/4b01295838ea89e3f1355bbe4cb5cf98aa6108cd) | 2026-10-22 | the Cygne and Mednafen teams and libretro contributors | [GPL-2.0](licenses/GPL-2.0.txt) |
| Handy | Atari Lynx | `handy` | [Handy 0.97 bc55d46](https://github.com/libretro/libretro-handy/tree/bc55d462f0b2d6b073ea93dc552ebd73cec60fd1) | 2026-10-22 | K. Wilkins and libretro contributors | [zlib](licenses/Handy-zlib.txt) |
| Stella 2014 | Atari 2600 | `stella2014` | [Stella 2014 3.9.3 7d1361e](https://github.com/libretro/stella2014-libretro/tree/7d1361e407e63f29e52892655069e5fb4096e691) | 2026-10-22 | the Stella team and libretro contributors | [GPL-2.0](licenses/GPL-2.0.txt) |
| ProSystem | Atari 7800 | `prosystem` | [ProSystem 1.3e 8a88014](https://github.com/libretro/prosystem-libretro/tree/8a88014287c7a01cd568067e5a557d0a2b2a051f) | 2026-10-22 | Greg Stanton and libretro contributors | [GPL-2.0](licenses/GPL-2.0.txt) |
| PokeMini | Pokemon Mini | `pokemini` | [PokeMini v0.60](https://github.com/libretro/PokeMini/tree/132111b76343559860532a1ccc094f93f1ed5650) | 2026-10-22 | JustBurn and libretro contributors | [GPL-3.0](licenses/GPL-3.0.txt) |

PokeMini's own notice:

> PokeMini - Pokémon-Mini Emulator. Copyright (C) 2014 JustBurn
>
> This program is free software: you can redistribute it and/or modify it under the terms of the GNU General
> Public License as published by the Free Software Foundation, either version 3 of the License, or (at your
> option) any later version. This program is distributed in the hope that it will be useful, but WITHOUT ANY
> WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
> GNU General Public License for more details.

PCSX ReARMed's license file adds that its `PSEmu Plugin Defs.h` is in the public domain, contrary to that
file's header.

## Getting the source code

The complete source code of every core above, at the exact commit listed, is attached to each
[GitHub release](https://github.com/An0mz/RetroHandhelds/releases) of the mod as
`retrohandhelds-<version>-core-sources.tar`. If it is ever unavailable there, anyone holding this
notice may ask for a copy through the [issue tracker](https://github.com/An0mz/RetroHandhelds/issues)
for three years after the mod version they received was last distributed, for no more than the cost
of providing it.

## Libraries

| Library | In | Version and source | Author | License |
|---|---|---|---|---|
| Forge Config API Port | Fabric jar, `META-INF/jars/` | [21.1.6](https://github.com/Fuzss/forge-config-api-port) for Minecraft 1.21.1 | Fuzs | [MPL-2.0](licenses/MPL-2.0.txt) |
| Night Config (`core`, `toml`) | inside Forge Config API Port | [3.8.0](https://github.com/TheElectronWill/night-config) | TheElectronWill | LGPL-3.0, text in Forge Config API Port's jar |

## Build files

Based on the [NeoForge MDK](https://github.com/NeoForged/MDK) template, by the NeoForged project
([MIT](licenses/NeoForge-MDK-MIT.txt)).
