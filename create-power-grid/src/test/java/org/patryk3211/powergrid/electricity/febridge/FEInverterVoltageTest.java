package org.patryk3211.powergrid.electricity.febridge;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FEInverterVoltageTest {
    @Test
    void voltsFollowStoredEnergy() {
        assertEquals(0, FEInverterVoltage.voltsForEnergy(0, 2, 0));
        assertEquals(3000, FEInverterVoltage.voltsForEnergy(6000, 2, 0));
        assertEquals(10000, FEInverterVoltage.voltsForEnergy(20000, 2, 0));
        assertEquals(5000, FEInverterVoltage.voltsForEnergy(20000, 2, 0.5));
        assertEquals(0, FEInverterVoltage.voltsForEnergy(20000, 2, 1));
    }

    @Test
    void hugeOrBrokenRatesStayFinite() {
        assertEquals(0, FEInverterVoltage.voltsForEnergy(Integer.MAX_VALUE, 0, 0));
        assertEquals(0, FEInverterVoltage.voltsForEnergy(20000, Double.NaN, 0));
        assertEquals(0, FEInverterVoltage.voltsForEnergy(20000, 2, Double.NaN));
        double full = FEInverterVoltage.voltsForEnergy(Integer.MAX_VALUE, 2, 0);
        assertEquals(Integer.MAX_VALUE / 2.0, full, 1);
    }

    @Test
    void smallBufferWobbleDoesNotRepublish() {
        var held = FEInverterVoltage.stepVoltage(10000, 0, 20000, 2, 0);
        var wobble = FEInverterVoltage.stepVoltage(held.published(), 0, 19000, 2, 0);
        assertEquals(10000, wobble.published());
        var moved = FEInverterVoltage.stepVoltage(held.published(), 0, 6000, 2, 0);
        assertEquals(3000, moved.published());
    }

    @Test
    void oneEmptyTickDoesNotCutTheLine() {
        var live = FEInverterVoltage.stepVoltage(10000, 0, 20000, 2, 0);
        var dipped = FEInverterVoltage.stepVoltage(live.published(), live.emptyTicks(), 0, 2, 0);
        assertEquals(10000, dipped.published());
        var still = dipped;
        for(int i = 1; i < FEInverterVoltage.EMPTY_HOLD_TICKS; i++)
            still = FEInverterVoltage.stepVoltage(still.published(), still.emptyTicks(), 0, 2, 0);
        assertEquals(0, still.published());
    }

    @Test
    void hugeWattBillDrainsTheBufferOnce() {
        assertEquals(15, FEInverterVoltage.energyCost(3, 0.5, 10, 1000));
        assertEquals(100, FEInverterVoltage.energyCost(1e20, 1e20, 10, 100));
        assertEquals(0, FEInverterVoltage.energyCost(Double.POSITIVE_INFINITY, 1, 10, 100));
        assertEquals(0, FEInverterVoltage.energyCost(10, 1, 10, 0));
    }
}
