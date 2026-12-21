package net.justmili.mcl.v2.lib.ttomle.data;

import net.justmili.mcl.v2.lib.ttomle.elements.TomlDottedElementName;
import net.justmili.mcl.v2.lib.ttomle.elements.TomlField;

import java.util.*;

// add some stuff for indenting style.
public class TomlInlineTable extends TomlVariable {

    public List<TomlField> tableContents;

    public TomlInlineTable() {
        tableContents = new ArrayList<>();
    }

    public TomlInlineTable(List<TomlField> tableContents) {
        this.tableContents = tableContents;
    }

    public void add(TomlField field) {
        tableContents.add(field);
    }

    @Override
    public String toString() {
        if (tableContents.isEmpty()) {
            return "{}";
        }
        if (tableContents.size() == 1) {
            return "{" + tableContents.get(0).toString() + "}";
        }
        StringBuilder builder = new StringBuilder();
        builder.append("{");

        builder.append(tableContents.get(0).toString());

        for (int i = 1;i<tableContents.size()-1;i++) {
            builder.append(",");
            builder.append(tableContents.get(i).toString());
        }

        builder.append(",");
        builder.append(tableContents.get(tableContents.size()-1));
        builder.append("}");
        return builder.toString();
    }
}
