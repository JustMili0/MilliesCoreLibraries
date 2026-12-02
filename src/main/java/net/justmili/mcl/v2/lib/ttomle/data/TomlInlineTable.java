package net.justmili.mcl.v2.lib.ttomle.data;

import net.justmili.mcl.v2.lib.ttomle.elements.TomlDottedElementName;

import java.util.HashMap;
import java.util.Map;

public class TomlInlineTable extends TomlVariable {

    public Map<TomlDottedElementName, TomlVariable> tableContents;

    public TomlInlineTable() {
        tableContents = new HashMap<>();
    }

    public TomlInlineTable(Map<TomlDottedElementName, TomlVariable> tableContents) {
        this.tableContents = tableContents;
    }

    public void put(TomlDottedElementName name, TomlVariable variable) {
        tableContents.put(name, variable);
    }

}
