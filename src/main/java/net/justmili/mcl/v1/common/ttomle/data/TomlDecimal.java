package net.justmili.mcl.v1.common.ttomle.data;

import net.justmili.mcl.v1.common.ttomle.builder.TomlBuildingException;
import net.justmili.mcl.v1.common.ttomle.util.TomlNumberUtils;

public class TomlDecimal extends TomlVariable implements TomlNumber {

    public double value;
    public TomlInteger exponent;
    public boolean hasExponent;

    public TomlDecimal(double value) {
        this.value = value;
        this.exponent = new TomlInteger(0, TomlNumberType.DECIMAL);
        this.hasExponent = false;
    }

    public TomlDecimal(double value, TomlInteger exponent) {
        this.value = value;
        this.exponent = exponent;
        this.hasExponent = true;
    }

    @Override
    public String toString() {
        if (hasExponent) {
            if (value > (10 ^ 7)) {
                try {
                    throw new TomlBuildingException("Decimal with value: " + value + " and exponent " + exponent + " is too large have a separate exponent");
                } catch (TomlBuildingException e) {
                    throw new RuntimeException(e);
                }
            }
            if (value < -(10 ^ 3)) {
                try {
                    throw new TomlBuildingException("Decimal with value: " + value + " and exponent " + exponent + " is too small have a separate exponent");
                } catch (TomlBuildingException e) {
                    throw new RuntimeException(e);
                }
            }
            return TomlNumberUtils.toTomlFloatString(value) + "E" + exponent.value;
        }
        return TomlNumberUtils.toTomlFloatString(value);
    }

}
