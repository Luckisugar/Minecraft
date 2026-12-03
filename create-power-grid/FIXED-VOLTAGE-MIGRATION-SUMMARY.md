# Fixed-Voltage Migration Summary

## Status

This is an in-progress migration of Create: Power Grid from its dynamic circuit simulation to a simplified fixed-voltage model. The core model and a number of common devices have been changed, but this is **not yet a complete conversion of every device and feature**. Advanced features that still depend on current, resistance, or analog circuit behavior may not work as intended with the new model.

The built mod jar was **not installed** into the user's Minecraft or CurseForge instance.

## Implemented

- Added `FixedVoltageBudget` to add source voltages and allocate a shared voltage budget across enabled fixed-voltage loads. If total demand exceeds supply, each load receives a proportional share. A load's output scale is based on its received voltage relative to its requirement.
- Added `FixedVoltageLoadWire` to represent fixed-voltage loads and zero-requirement voltage probes.
- Changed the live electrical-network tick/preparation path to use fixed-voltage allocation and polarity propagation instead of the MNA solve for normal network behavior.
- Kept polarity checking: connecting positive and negative sides through conductive wiring is detected as a short and disables load allocation while the short remains.
- Separated conductive connections from loads: `connect()` represents wiring; explicit `connectLoad(...)` represents a consuming device. This avoids charging internal wires and measurement probes as loads.
- Assigned fixed output values to common sources, including generators (450 V default), solar panels (500 V default), batteries, creative sources, and the redstone converter (12 V when active).
- Simplified the FE inverter to use a fixed-voltage output and fixed FE conversion/drain settings.
- Migrated a number of common devices to fixed-voltage loads or output scaling, including motors, fans, pumps, heaters, alarms, electromagnets, contactors, lights, and selected circuit-board components.
- Updated voltage/power/energy gauges and the redstone-converter Ponder tutorial for the simplified behavior.
- Set the relevant explosion and overheating defaults to disabled.
- Added unit tests for voltage-budget arithmetic and network behavior, including the 500 V + 450 V + 450 V source example, polarity shorts, open loads, and voltage probes.

## Expected model behavior

For example, a 500 V solar source and two 450 V generators provide a 1,400 V budget. A single 12 V fixed load receives its full 12 V, leaving 1,388 V for other loads. If enabled loads collectively require more voltage than is available, all receive a proportional reduction; their output scale indicates how far below their nominal requirement they are operating.

This model intentionally does not calculate current or power for these fixed loads. It is not a full electrical simulation, and the remaining dynamic features listed below are not guaranteed to follow this behavior.

## Known incomplete areas

- Transformers, variacs, rheostats, and some analog circuit-board behavior still rely on the former dynamic circuit model.
- Other current-dependent mechanics—including some meters, spark behavior, tubes/CRT behavior, and entity/wire interactions—have not all been redesigned as fixed-voltage mechanics.
- The legacy full test suite contains tests that expect MNA behavior removed by this migration. Only the focused fixed-voltage tests were verified in the final validation run; the full test suite has not been made green.
- The Forge sources-jar/remapping task has a separate Gradle failure. The mod build succeeded when the sources-jar tasks were excluded.

## Validation performed

Using Java 21:

- The focused `FixedVoltageBudgetTest` and `FixedVoltageNetworkTest` tests passed.
- `:forge:compileJava` passed.
- `:forge:build` passed with `:forge:sourcesJar` and `:forge:remapSourcesJar` excluded. The normal sources-jar path fails due to a Gradle task-ordering issue; an earlier build also encountered a duplicate sources resource.
- `git diff --check` passed.

## Build output

The generated Forge jar is:

`forge/build/libs/powergrid-mc1.21.1-0.6.2-0938be06.jar`

It is a development build from this checkout, not a released or installed modpack build. Back up the existing pack and test the jar in a separate instance before using it in a survival world.
