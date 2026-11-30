package org.patryk3211.powergrid.electricity.febridge;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.collections.ModdedConfigs;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.sim.FixedVoltageLoadWire;
import org.patryk3211.powergrid.electricity.sim.node.ProvidedVoltageSourceCoupling;

public class FEInverterBlockEntity extends ElectricBlockEntity {
    private ProvidedVoltageSourceCoupling outputSource;
    private FixedVoltageLoadWire control;
    private float publishedVolts;
    private int emptyTicks;
    private long sampledGameTime = Long.MIN_VALUE;

    public FEInverterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private float rawThrottling() {
        double limit = ModdedConfigs.server().electricity.feInverterControlVoltage.get();
        if(!(limit > 0) || !Double.isFinite(limit))
            return 0;
        return Mth.clamp((float) (control.potentialDifference() / limit), 0, 1);
    }

    public static int energyBufferSize() {
        return ModdedConfigs.server().electricity.feInverterBufferSize.get();
    }

    @Override
    public void electricalTick() {
        super.electricalTick();
        if(outputSource == null)
            return;
        int stored = storedEnergy();
        int cost = FEInverterVoltage.energyCost(outputSource.getVoltage(), outputSource.getSuppliedAmps(),
                ModdedConfigs.server().electricity.forgeEnergyPerWatt.getF(), stored);
        if(cost > 0) {
            useEnergy(cost);
            setUnsaved();
        }
    }

    protected float outputVoltage() {
        long now = level == null ? sampledGameTime + 1 : level.getGameTime();
        if(now != sampledGameTime) {
            sampledGameTime = now;
            var next = FEInverterVoltage.stepVoltage(publishedVolts, emptyTicks, storedEnergy(),
                    ModdedConfigs.server().electricity.forgeEnergyPerVolt.getF(), rawThrottling());
            publishedVolts = next.published();
            emptyTicks = next.emptyTicks();
        }
        return publishedVolts;
    }

    @Override
    public void buildCircuit(CircuitBuilder builder) {
        builder.setTerminalCount(3);
        outputSource = new ProvidedVoltageSourceCoupling(builder.terminalNode(0), builder.terminalNode(1), 1);
        outputSource.setVoltageProvider(this::outputVoltage);
        builder.add(outputSource);
        control = builder.connectLoad(ModdedConfigs.server().electricity.feInverterControlVoltage.get(), 0,
                builder.terminalNode(2), builder.terminalNode(1));
    }

    protected void useEnergy(int amount) {
        throw new AssertionError("Unimplemented");
    }

    protected int storedEnergy() {
        throw new AssertionError("Unimplemented");
    }
}
