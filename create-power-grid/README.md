# Create: Power Grid — simplified server build

Unofficial NeoForge server build of [Create: Power Grid](https://github.com/patryk3211/PowerGrid) 0.6.2 for Minecraft 1.21.1. The server decides the electrical math. Joining players keep the original `powergrid` 0.6.2 jar.

Upstream commit: [`0938be06`](https://github.com/patryk3211/PowerGrid/commit/0938be067fb71f311b3e5fd6c5f7cdaed722e241). No new blocks, items, menus, or network packets.

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62b47a)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-21.1-1d1d1f)](https://neoforged.net/)
[![License](https://img.shields.io/badge/License-Apache--2.0-blue)](./LICENSE)

## Contents

- [Install](#install)
- [How power works](#how-power-works)
- [Generators](#generators)
- [Solar](#solar)
- [Other machines](#other-machines)
- [Build](#build)
- [Português](#português)
- [License](#license)

## Install

Put the server jar in the NeoForge server `mods` folder. Do not send it to clients.

Use `powergrid-mc1.21.1-0.6.2-stepdown-lightfix.jar` from the [light-fix release](https://github.com/Luckisugar/Minecraft/releases/tag/create-power-grid-0.6.2-lightfix). The file whose name ends in `-dev-shadow.jar` is not the one you install.

Clients stay on the normal Power Grid 0.6.2 jar from the modpack.

## How power works

Sources on the same wire add together. Volts add and amps add. A gauge shows that line voltage.

A positive terminal tied to a negative terminal through a normal wire shorts that wire and cuts its loads. Other separate wires stay up. Nothing explodes from extra voltage.

Machines run at full strength when the line is at or above their rating and enough amps are left. A lower voltage runs them at that fraction. If the machines want more amps than the wire has, everything on that wire scales down together.

The multimeter's current mode reads the drop along the wire it is clamped to. A normal wire sits at the same voltage on both ends, so that reading stays at 0 A. The amps are still there for the machines.

## Generators

The clutch does not make power by itself. Full voltage is Create's shaft speed cap, 256 RPM on this pack. The generator's own overspeed limit is much higher and is not full power.

| Part | At 256 RPM |
| --- | --- |
| Normal induction rotor | 3120 V |
| Large induction rotor | 6240 V |
| Winding block within two blocks | 18 A |
| Conductive casing or generator housing within two blocks | 3 A |

Speed scales the voltage. Four normal rotors at 103 RPM are about 5020 V. Half speed is half voltage. Windings and casings do not add volts.

## Solar

Every solar panel block counts, including each panel on a bearing.

| Sun | One panel |
| --- | --- |
| Full sun | 36 V and 1.5 A |
| Shade | 36 V, amps fall with the light |
| Dark | 0 V and 0 A |

Several panels and several bearings on one wire stack. Three bearings do not stay at 36 V.

## Other machines

- A resistor drops volts by the amps passing through it times its ohms. With nothing drawing, the drop is 0.
- A transformer's output voltage is the input times secondary turns divided by primary turns. The amps go the other way. Feeding the high-turn side steps the voltage down: a 10:1 with 3000 V on the high side reads 300 V on the low side.
- A variac does the same with its shaft.
- The basin heater is a 10 ohm coil. More volts make more heat.
- Lamps use their own ratings: 12 V, 120 V, and 240 V.
- Motors are 12 V and 4 A. Fans, pumps, alarms, electromagnets, and ordinary heaters are 12 V and 2 A.
- The FE inverter voltage is the FE in its buffer divided by `forgeEnergyPerVolt` (2 on this pack). 6000 FE is 3000 V. A full 20000 FE buffer is 10000 V. The control wire turns it down. It spends 10 FE per watt actually delivered. A small buffer wobble does not move the voltage.
- The device connector turns the watts it draws into FE. Its cap is the line voltage times 2 FE each tick.
- A factory light changes brightness in place. A brightness step does not delete and rebuild the light column.

## Build

JDK 21 is required. From this folder:

```bat
gradlew.bat :forge:build -x sourcesJar -x remapSourcesJar
```

The installable jar is written to `forge\build\libs\powergrid-mc1.21.1-0.6.2-0938be06.jar`.

## Português

Versão de servidor, não oficial, do Create: Power Grid 0.6.2 para Minecraft 1.21.1. O servidor faz a conta. Quem entra no mundo continua com o jar original.

Instale só no servidor o arquivo `powergrid-mc1.21.1-0.6.2-stepdown-lightfix.jar` da [release de correção](https://github.com/Luckisugar/Minecraft/releases/tag/create-power-grid-0.6.2-lightfix). Não use o arquivo que termina em `-dev-shadow.jar`.

Fontes no mesmo fio somam volts e amperes. Ligar positivo com negativo derruba só aquele fio. Nada explode por sobra de tensão.

Um gerador com quatro rotores normais a 103 RPM fica em cerca de 5020 V. A 256 RPM, cada rotor normal vale 3120 V e cada rotor grande vale 6240 V. Cada bobina a até dois blocos soma 18 A. Cada carcaça condutiva ou carcaça de gerador nessa distância soma 3 A.

Cada bloco de painel solar, inclusive os de um bearing, dá 36 V e 1,5 A em sol pleno. Sombra corta a corrente. No escuro o painel fica em zero. Vários painéis no mesmo fio somam.

O modo de corrente do multímetro marca 0 A num fio comum, porque as duas pontas estão na mesma tensão. As máquinas ainda usam a corrente disponível.

Um transformador 10:1 alimentado pelo lado de mais espiras reduz a tensão. 3000 V nesse lado saem como 300 V no lado de menos espiras. A corrente vai no sentido contrário.

O inversor FE acompanha o FE guardado no buffer. Com 2 FE por volt, 6000 FE dão 3000 V e um buffer cheio de 20000 FE dá 10000 V. O pino verde ainda reduz essa tensão. Uma oscilação pequena do buffer não muda a tensão publicada.

Uma luz de fábrica muda o brilho no lugar. Esse passo não apaga e recria a coluna de luz.

## License

The upstream project is Apache-2.0. See [LICENSE](./LICENSE) and [NOTICE](./NOTICE). This folder is a modified server-side build, not the official mod.
