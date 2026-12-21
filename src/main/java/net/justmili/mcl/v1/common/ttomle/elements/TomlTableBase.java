package net.justmili.mcl.v1.common.ttomle.elements;

public abstract class TomlTableBase extends TomlElement {


    public TomlTableBase(TomlDottedElementName name) {
        this.name = name;
    }

    public int getTableDepth() {
        int depth = name.depth() - 1;
        if (depth < 1) return 0;
        return depth;
    }
}