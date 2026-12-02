package net.justmili.mcl.v2.lib.ttomle.data;

public class TomlInteger extends TomlVariable implements TomlNumber {

    public long value;
    public TomlNumberType type;

    public TomlInteger(long value, TomlNumberType type) {
        this.value = value;
        this.type = type;
    }

    public String toString() {
        return Long.toString(value);
    }
}
