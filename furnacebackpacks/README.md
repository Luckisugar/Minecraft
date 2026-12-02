# Furnace Backpacks

[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62b47a)](https://www.minecraft.net/)
[![NeoForge 21.1](https://img.shields.io/badge/NeoForge-21.1.248-e04e14)](https://neoforged.net/)
[![Release 1.0.1](https://img.shields.io/badge/release-1.0.1-blue)](https://github.com/Luckisugar/Minecraft/releases/tag/furnacebackpacks-1.0.1)
[![License MIT](https://img.shields.io/badge/license-MIT-lightgrey)](./LICENSE)

Server-side Iron Furnaces speeds for the Sophisticated Backpacks auto-smelting upgrade. Built for Infinity Legacy II. The jar adds no items, so players do not install it.

![Tier outlines](./docs/tiers.png)

## Contents

- [Install](#install)
- [Crafting](#crafting)
- [Colors](#colors)
- [Build](#build)
- [Português](#português)

## Install

1. Stop the server.
2. Put `furnacebackpacks-1.0.1.jar` in the server `mods` folder, next to Sophisticated Backpacks, Sophisticated Core, and Iron Furnaces.
3. Remove any older `furnacebackpacks` jar.
4. Start the server.

Leave the jar off clients.

Cook time, and the batch size of the last three tiers, is read from `ironfurnaces-common.toml`. A coal still smelts the same number of items on the single-item tiers. Allthemodium, Vibranium, and Unobtainium smelt their whole batch in one burn.

## Crafting

Shapeless. Use the Iron Furnaces upgrade item you would use on the furnace block, plus the auto-smelter of the tier that upgrade expects.

| You have | Plus | You get |
|---|---|---|
| Auto-Smelting Upgrade | Copper Furnace Upgrade | Copper |
| Auto-Smelting Upgrade | Iron Furnace Upgrade | Iron |
| Copper | Copper to Iron Upgrade | Iron |
| Copper | Copper to Silver Upgrade | Silver |
| Iron | Iron to Silver Upgrade | Silver |
| Iron | Iron to Gold Upgrade | Gold |
| Silver | Silver to Gold Upgrade | Gold |
| Gold | Gold to Diamond Upgrade | Diamond |
| Diamond | Diamond to Emerald Upgrade | Emerald |
| Diamond | Diamond to Crystal Upgrade | Crystal |
| Emerald | Emerald to Obsidian Upgrade | Obsidian |
| Crystal | Crystal to Obsidian Upgrade | Obsidian |
| Obsidian | Obsidian to Netherite Upgrade | Netherite |
| Netherite | Netherite to Allthemodium Upgrade | Allthemodium |
| Allthemodium | Allthemodium to Vibranium Upgrade | Vibranium |
| Vibranium | Vibranium to Unobtainium Upgrade | Unobtainium |

The result is a new upgrade. Filters and cook progress on the item you put in the grid are not kept.

One cooking upgrade per backpack. These replace the auto-smelter.

## Colors

Minecraft does not send a server mod's textures to clients. The outlines are in `furnacebackpacks-resources.zip` from the same release.

- On your client, put the zip in `resourcepacks` and enable **Furnace Backpacks**.
- For everyone else, host the zip and set `resource-pack` and `resource-pack-sha1` in `server.properties`.

Without the pack, the icon stays the original gold frame and the item name still says the tier.

The frame colors are recolors of the Sophisticated Backpacks auto-smelting upgrade icon, for use with that mod.

## Build

Copy `sophisticatedcore` and `ironfurnaces` for 1.21.1 into `libs/`, using the names in `gradle.properties`. Those jars are not in this repo.

```powershell
.\gradlew.bat build
```

The installable jar is `build/libs/furnacebackpacks-1.0.1.jar`. The resource pack zip is next to it.

To redraw the outlines, pass the auto-smelting upgrade PNG:

```powershell
python tools/make_assets.py path\to\auto_smelting_upgrade.png
```

## What this does not do

Iron Furnaces augments are not included. Smoker and blast-furnace recipes stay on those backpack upgrades. The million furnace and the rainbow furnace are not included.

## Star history

[![Star History Chart](https://api.star-history.com/svg?repos=Luckisugar/Minecraft&type=Date)](https://star-history.com/#Luckisugar/Minecraft&Date)

## Português

Velocidade das Iron Furnaces no upgrade de auto-smelting da Sophisticated Backpacks. O jar fica só no servidor. Ele não registra item novo, então ninguém instala no client.

### Instalar

1. Pare o servidor.
2. Coloque `furnacebackpacks-1.0.1.jar` na pasta `mods` do servidor, junto de Sophisticated Backpacks, Sophisticated Core e Iron Furnaces.
3. Apague qualquer jar antigo de `furnacebackpacks`.
4. Ligue o servidor.

O tempo de cozimento e, nos três últimos, a quantidade por fornada, saem de `ironfurnaces-common.toml`. Nos tiers de um item, um carvão ainda funde a mesma quantidade. Allthemodium, Vibranium e Unobtainium fundem o lote inteiro numa queima.

### Craft

Sem forma. O mesmo item de upgrade das Iron Furnaces que você usaria no bloco, mais o auto-smelter do tier que esse upgrade espera.

| Você tem | Mais | Resultado |
|---|---|---|
| Auto-Smelting Upgrade | Copper Furnace Upgrade | Cobre |
| Auto-Smelting Upgrade | Iron Furnace Upgrade | Ferro |
| Cobre | Copper to Iron Upgrade | Ferro |
| Cobre | Copper to Silver Upgrade | Prata |
| Ferro | Iron to Silver Upgrade | Prata |
| Ferro | Iron to Gold Upgrade | Ouro |
| Prata | Silver to Gold Upgrade | Ouro |
| Ouro | Gold to Diamond Upgrade | Diamante |
| Diamante | Diamond to Emerald Upgrade | Esmeralda |
| Diamante | Diamond to Crystal Upgrade | Cristal |
| Esmeralda | Emerald to Obsidian Upgrade | Obsidiana |
| Cristal | Crystal to Obsidian Upgrade | Obsidiana |
| Obsidiana | Obsidian to Netherite Upgrade | Netherite |
| Netherite | Netherite to Allthemodium Upgrade | Allthemodium |
| Allthemodium | Allthemodium to Vibranium Upgrade | Vibranium |
| Vibranium | Vibranium to Unobtainium Upgrade | Unobtainium |

O resultado é um upgrade novo. Filtros e progresso de cozimento não passam. Faça o tier antes de carregar o upgrade. Continua valendo um upgrade de cozimento por mochila.

### Cores

O Minecraft não envia a textura de um mod que só está no servidor. As bordas estão em `furnacebackpacks-resources.zip`, no mesmo release.

- No seu client, coloque o zip em `resourcepacks` e ative **Furnace Backpacks**.
- Para o resto do pessoal, hospede o zip e aponte `resource-pack` e `resource-pack-sha1` no `server.properties`.

Sem o pacote, o ícone continua dourado e o nome ainda diz o tier.

As cores são um recolor do ícone de auto-smelting da Sophisticated Backpacks, para usar com esse mod.

### Compilar

Copie os jars de `sophisticatedcore` e `ironfurnaces` para 1.21.1 para a pasta `libs/`, com os nomes de `gradle.properties`. Esses jars não estão neste repositório.

```powershell
.\gradlew.bat build
```

O jar instalável é `build/libs/furnacebackpacks-1.0.1.jar`.

### O que fica de fora

Augments das Iron Furnaces não entram. Receitas de defumador e de alto-forno continuam nos upgrades próprios. Million furnace e rainbow furnace ficam de fora.
