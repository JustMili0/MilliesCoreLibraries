package net.justmili.mcl.v1.common.ttomle.data;

public class TomlBoolean extends TomlVariable {

    public boolean value;

    public TomlBoolean(boolean value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

}
