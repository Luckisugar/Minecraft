# Furnace Backpacks

[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62b47a)](https://www.minecraft.net/)
[![NeoForge 21.1](https://img.shields.io/badge/NeoForge-21.1.248-e04e14)](https://neoforged.net/)
[![Release 1.3.0](https://img.shields.io/badge/release-1.3.0-blue)](https://github.com/Luckisugar/furnace-backpacks/releases)
[![License MIT](https://img.shields.io/badge/license-MIT-lightgrey)](./LICENSE)

Iron Furnaces speeds as real Sophisticated Backpacks smelting and auto-smelting upgrades. Built for Infinity Legacy II. The jar registers one upgrade item per furnace tier for each, with the colored icons in the mod.

![Tier outlines](./docs/tiers.png)

## Contents

- [Install](#install)
- [Crafting](#crafting)
- [Colors](#colors)
- [Build](#build)
- [Português](#português)

## Install

1. Stop the server and the client.
2. Put `furnacebackpacks-1.3.0.jar` in both `mods` folders, next to Sophisticated Backpacks, Sophisticated Core, and Iron Furnaces.
3. Remove any older `furnacebackpacks` jar.
4. Start them again.

An upgrade crafted before 1.1.0 still cooks at its tier. The new crafts give the registered items.

Cook time, and the batch size of the last three tiers, is read from `ironfurnaces-common.toml`. A coal still smelts the same number of items on the single-item tiers. Allthemodium, Vibranium, and Unobtainium smelt their whole batch in one burn.

Backpack cooking runs at 1.5× that Iron Furnaces tier. The furnace blocks stay at their own speed. A backpack upgrade cannot take a speed augment or a factory augment, so the extra speed is on the upgrade.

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

The result is the tier's own upgrade item. Filters and cook progress on the item you put in the grid are not kept.

One cooking upgrade per backpack. These replace the auto-smelter.

## Colors

The colored frames ship in the mod jar. Both sides need that jar.

Upgrades crafted before 1.1.0 keep the gold item id and pick up the colored model from this jar. The build still writes `furnacebackpacks-resources.zip` next to the jar if you want that model override as a pack.

The frame colors are recolors of the Sophisticated Backpacks auto-smelting upgrade icon, for use with that mod.

## Build

`gradle.properties` points `pack_mods` at the Infinity Legacy II mods folder. The build compiles against the Sophisticated Core, Sophisticated Backpacks, and Iron Furnaces jars named there.

```powershell
.\gradlew.bat build
```

The installable jar is `build/libs/furnacebackpacks-1.3.0.jar`. The resource pack zip is next to it.

The plain Smelting Upgrade has the same tier chain as the auto-smelter. Use it where the table says Auto-Smelting Upgrade. One cooking upgrade per backpack still applies, so a smelting tier and an auto-smelting tier do not both fit.

To redraw the outlines, pass the auto-smelting upgrade PNG:

```powershell
python tools/make_assets.py path\to\auto_smelting_upgrade.png
```

## What this does not do

Iron Furnaces augments are not included. Smoker and blast-furnace recipes stay on those backpack upgrades. The million furnace and the rainbow furnace are not included.

## Star history

[![Star History Chart](https://api.star-history.com/svg?repos=Luckisugar/furnace-backpacks&type=Date)](https://star-history.com/#Luckisugar/furnace-backpacks&Date)

## Português

Velocidade das Iron Furnaces em upgrades de auto-smelting de verdade da Sophisticated Backpacks. O jar registra um item por tier, com o ícone colorido. Servidor e client instalam.

### Instalar

1. Pare o servidor e o client.
2. Coloque `furnacebackpacks-1.3.0.jar` nas duas pastas `mods`, junto de Sophisticated Backpacks, Sophisticated Core e Iron Furnaces.
3. Apague qualquer jar antigo de `furnacebackpacks`.
4. Ligue de novo.

Um upgrade feito antes da 1.1.0 continua fundindo no tier dele. Os crafts novos dão os itens registrados.

O tempo de cozimento e, nos três últimos, a quantidade por fornada, saem de `ironfurnaces-common.toml`. Nos tiers de um item, um carvão ainda funde a mesma quantidade. Allthemodium, Vibranium e Unobtainium fundem o lote inteiro numa queima.

Na mochila, a fundição roda a 1,5× a velocidade desse tier da Iron Furnaces. Os blocos de fornalha ficam na velocidade deles. O upgrade da mochila não aceita speed augment nem factory augment, então a velocidade extra fica no upgrade.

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

O resultado é o item daquele tier. Filtros e progresso de cozimento não passam. Faça o tier antes de carregar o upgrade. Continua valendo um upgrade de cozimento por mochila.

### Cores

As bordas coloridas vêm no jar. Os dois lados precisam dele.

Upgrades feitos antes da 1.1.0 continuam no item dourado e pegam o modelo colorido desse jar. O build ainda gera `furnacebackpacks-resources.zip` ao lado do jar.

As cores são um recolor do ícone de auto-smelting da Sophisticated Backpacks, para usar com esse mod.

### Compilar

O `gradle.properties` aponta `pack_mods` para a pasta mods do Infinity Legacy II. A compilação usa os jars de Sophisticated Core, Sophisticated Backpacks e Iron Furnaces com os nomes de lá.

```powershell
.\gradlew.bat build
```

O jar instalável é `build/libs/furnacebackpacks-1.3.0.jar`.

O upgrade de fundição comum tem a mesma cadeia de tiers. Use ele no lugar do auto-smelting na tabela. Continua valendo um upgrade de cozimento por mochila.

### O que fica de fora

Augments das Iron Furnaces não entram. Receitas de defumador e de alto-forno continuam nos upgrades próprios. Million furnace e rainbow furnace ficam de fora.
