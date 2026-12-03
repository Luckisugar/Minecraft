# Stock Terminal

[![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62b47a)](https://www.minecraft.net/)
[![NeoForge 21.1](https://img.shields.io/badge/NeoForge-21.1.248-e04e14)](https://neoforged.net/)
[![Create 6.0.10](https://img.shields.io/badge/Create-6.0.10-f2c14e)](https://modrinth.com/mod/create)
[![Release 1.0.0](https://img.shields.io/badge/release-1.0.0-blue)](https://github.com/Luckisugar/stock-terminal/releases)
[![License MIT](https://img.shields.io/badge/license-MIT-lightgrey)](./LICENSE)

Handheld pull terminal for a Create stock network, plus a Manual Packager. Built for Infinity Legacy II.

The terminal lists what the loaded stock links can see. Click an item to queue it in the slots at the bottom. With the address empty, Get pulls that order straight into your inventory. Write an address and the button becomes Send: a real package, the same way a stock ticker does it. Nothing is deposited back into the network.

![Stock Terminal](./docs/terminal.png)

![Manual Packager](./docs/packager.png)

## Contents

- [Install](#install)
- [Stock Terminal](#stock-terminal)
- [Manual Packager](#manual-packager)
- [Build](#build)
- [Português](#português)

## Install

Requires Create `6.0.10` on the `6.0` line, NeoForge `21.1.248`, Minecraft `1.21.1`. Curios is optional. If Curios is installed, both items equip in any curio slot.

1. Stop the server and the client.
2. Put `stockterminal-1.0.0.jar` in both `mods` folders, next to Create.
3. Remove any older `stockterminal` jar. Client and server have to be this same jar.
4. Start them again.

## Stock Terminal

Craft: ender pearl on top, brass sheet, transmitter, brass sheet, precision mechanism underneath.

| | | |
|---|---|---|
| | Ender pearl | |
| Brass sheet | Transmitter | Brass sheet |
| | Precision mechanism | |

1. Right-click a stock link or a stock ticker. The terminal links to that network. A locked network refuses anyone who cannot use the ticker. Sneak-right-click does not rebind it.
2. Right-click air to open it. **Y** opens one from your inventory, your offhand, or a curio slot, and prefers a linked terminal. Change the key under Controls, Stock Terminal.
3. Click an item to add it to the order. Shift-click adds a stack, ctrl-click adds 10, right-click or the scroll wheel takes some back. Nothing goes onto the cursor.
4. An empty address says Get and pulls the order into your inventory, capped by free space. A written address says Send and asks the network to package it. A blank address never broadcasts.
5. To reset the link, craft that terminal alone. You get a new, unlinked one.

Stock in an unloaded chunk is not listed and cannot be pulled.

## Manual Packager

Craft: brass, cardboard block, brass, iron, packager, iron, and a stick.

| | | |
|---|---|---|
| Brass sheet | Cardboard block | Brass sheet |
| Iron ingot | Packager | Iron ingot |
| | Stick | |

**U** opens it from your inventory, your offhand, or a curio slot. Right-click works while it is in your hand.

It packs up to nine stacks into a real Create package and writes the address on the package. The address stays on the packager too, so the field is filled the next time you open it. Left-click the field to edit it. Right-click the field to clear it.

The button says Pack while the nine slots have items. Put an existing package in the package slot, with the nine slots empty, and the button says Unpack. Unpacking copies that package's address onto the packager.

The packager you opened the screen with cannot be picked onto the cursor or shift-clicked into the package.

## Build

Java 21. `gradle.properties` points `create_jar` and `curios_jar` at jars on your machine. Create is not bundled. From this folder:

```powershell
.\gradlew.bat build
```

The installable jar is `build/libs/stockterminal-1.0.0.jar`.

## Star history

[![Star History Chart](https://api.star-history.com/svg?repos=Luckisugar/stock-terminal&type=Date)](https://star-history.com/#Luckisugar/stock-terminal&Date)

## Português

Terminal de mão para puxar itens de uma rede de estoque do Create, mais um Empacotador Manual. O servidor e cada cliente precisam do mesmo jar.

![Terminal de Estoque](./docs/terminal.png)

![Empacotador Manual](./docs/packager.png)

### Instalar

Create `6.0.10`, NeoForge `21.1.248`, Minecraft `1.21.1`. Curios é opcional. Com Curios, os dois itens equipam em qualquer espaço.

1. Pare o servidor e o client.
2. Coloque `stockterminal-1.0.0.jar` nas duas pastas `mods`, junto do Create.
3. Apague qualquer jar antigo de `stockterminal`. Client e servidor têm que ser este mesmo jar.
4. Ligue de novo.

### Terminal de Estoque

A receita é pérola do ender, duas chapas de latão, um transmitter e um precision mechanism.

1. Clique direito num stock link ou num stock ticker. O terminal liga nessa rede. Rede trancada recusa quem não pode usar o ticker. Agachar e clicar não religa.
2. Clique direito no ar para abrir. **Y** abre do inventário, da mão secundária ou de um espaço de curio, e prefere um terminal já ligado. A tecla fica em Controles, Terminal de Estoque.
3. Clique num item para montar o pedido. Shift-clique adiciona um stack, ctrl-clique adiciona 10, clique direito ou a roda tira. Nada vai para o cursor.
4. Endereço vazio: o botão diz Pegar e manda o pedido para o inventário, até caber. Endereço escrito: o botão diz Enviar e pede o pacote para a rede. Endereço em branco não anuncia a rede.
5. Para resetar, coloque esse terminal sozinho na bancada. Sai um novo, sem ligação.

Estoque em chunk descarregado não aparece e não dá para puxar. O item não deposita.

### Empacotador Manual

A receita é duas chapas de latão, um bloco de papelão, dois lingotes de ferro, um packager e um graveto.

**U** abre do inventário, da mão secundária ou de um espaço de curio. Clique direito abre com ele na mão.

Embala até nove stacks num pacote de verdade do Create e grava o endereço no pacote. O endereço também fica no empacotador, então o campo abre preenchido. Clique esquerdo no campo edita. Clique direito no campo limpa.

O botão diz Embalar enquanto os nove espaços têm itens. Coloque um pacote no espaço de cima, com os nove vazios, e o botão diz Desembalar. Desembalar copia o endereço daquele pacote para o empacotador.

O empacotador que abriu a tela não sai no cursor e não entra nos espaços do pacote com shift-clique.
