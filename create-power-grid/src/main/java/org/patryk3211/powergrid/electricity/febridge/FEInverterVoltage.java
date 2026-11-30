package org.patryk3211.powergrid.electricity.febridge;

/**
 * FE inverter voltage and energy bill. No world access, so a tick is a few
 * arithmetic operations no matter how large the FE number is.
 */
final class FEInverterVoltage {
    /** Empty solves to ignore before the line drops. One dip must not strobe the network. */
    static final int EMPTY_HOLD_TICKS = 10;
    /** Keep the published voltage until the buffer moves past this fraction. */
    static final double VOLTAGE_HOLD_FRACTION = 0.05;

    private FEInverterVoltage() {
    }

    /**
     * Volts from FE currently in the buffer. {@code fePerVolt} is FE per volt.
     * A non-positive rate or a non-finite input is 0, never NaN.
     */
    static double voltsForEnergy(int stored, double fePerVolt, double throttle) {
        if(stored <= 0 || !(fePerVolt > 0) || !Double.isFinite(fePerVolt))
            return 0;
        if(!Double.isFinite(throttle) || throttle >= 1)
            return 0;
        if(throttle < 0)
            throttle = 0;
        double volts = (stored / fePerVolt) * (1 - throttle);
        if(!Double.isFinite(volts) || volts <= 0)
            return 0;
        if(volts > Float.MAX_VALUE)
            return Float.MAX_VALUE;
        return volts;
    }

    /**
     * FE owed for the watts just delivered. Huge wattage drains the buffer in one
     * subtraction. It does not loop and it does not overflow the int cost.
     */
    static int energyCost(double volts, double amps, double fePerWatt, int stored) {
        if(stored <= 0 || !(fePerWatt > 0) || !Double.isFinite(fePerWatt))
            return 0;
        if(!Double.isFinite(volts) || !Double.isFinite(amps))
            return 0;
        double watts = Math.abs(volts) * Math.max(0, amps);
        if(!Double.isFinite(watts) || watts <= 0)
            return 0;
        double cost = watts * fePerWatt;
        if(!Double.isFinite(cost) || cost >= stored)
            return stored;
        return (int) Math.ceil(cost);
    }

    record VoltageStep(float published, int emptyTicks) {
    }

    static VoltageStep stepVoltage(float published, int emptyTicks, int stored, double fePerVolt, double throttle) {
        if(!Double.isFinite(throttle) || throttle >= 1)
            return new VoltageStep(0, 0);
        if(stored <= 0) {
            int held = emptyTicks < EMPTY_HOLD_TICKS ? emptyTicks + 1 : emptyTicks;
            return new VoltageStep(held >= EMPTY_HOLD_TICKS ? 0 : published, held);
        }
        double sample = voltsForEnergy(stored, fePerVolt, throttle);
        if(!(published > 0))
            return new VoltageStep((float) sample, 0);
        double low = published * (1 - VOLTAGE_HOLD_FRACTION);
        double high = published * (1 + VOLTAGE_HOLD_FRACTION);
        if(sample < low || sample > high)
            return new VoltageStep((float) sample, 0);
        return new VoltageStep(published, 0);
    }
}
