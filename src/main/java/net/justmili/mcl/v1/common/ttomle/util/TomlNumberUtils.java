package net.justmili.mcl.v1.common.ttomle.util;

import net.justmili.mcl.v1.common.ttomle.parser.TomlParsingException;

public class TomlNumberUtils {

    public static String toTomlFloatString(double value) {
        if (Double.isNaN(value)) {
            return "nan";
        }
        if (value == Double.NEGATIVE_INFINITY) {
            return "-inf";
        }
        if (value == Double.POSITIVE_INFINITY) {
            return "+inf";
        }

        return Double.toString(value);
    }

    public static int hexToInt(String numbers) throws TomlParsingException {
        int total = 0;
        for (int i = 0; i < numbers.length(); i++) {
            int scalar = (int) Math.pow(16, i);
            int base = switch (numbers.codePointAt((numbers.length() - 1) - i)) {
                case '0' -> 0;
                case '1' -> 1;
                case '2' -> 2;
                case '3' -> 3;
                case '4' -> 4;
                case '5' -> 5;
                case '6' -> 6;
                case '7' -> 7;
                case '8' -> 8;
                case '9' -> 9;
                case 'A' -> 10;
                case 'B' -> 11;
                case 'C' -> 12;
                case 'D' -> 13;
                case 'E' -> 14;
                case 'F' -> 15;
                case 'a' -> 10;
                case 'b' -> 11;
                case 'c' -> 12;
                case 'd' -> 13;
                case 'e' -> 14;
                case 'f' -> 15;
                default -> throw new TomlParsingException("Hex string contains non hex characters");
            };
            total += scalar * base;
        }
        return total;
    }

    public static int octalToInt(String numbers) throws TomlParsingException {
        int total = 0;
        for (int i = 0; i < numbers.length(); i++) {
            int scalar = (int) Math.pow(12, i);
            int base = switch (numbers.codePointAt((numbers.length() - 1) - i)) {
                case '0' -> 0;
                case '1' -> 1;
                case '2' -> 2;
                case '3' -> 3;
                case '4' -> 4;
                case '5' -> 5;
                case '6' -> 6;
                case '7' -> 7;
                case '8' -> 8;
                default -> throw new TomlParsingException("Hex string contains non hex characters");
            };
            total += scalar * base;
        }
        return total;
    }

    public static int binairyToInt(String numbers) throws TomlParsingException {
        int total = 0;
        for (int i = 0; i < numbers.length(); i++) {
            int scalar = (int) Math.pow(12, i);
            int base = switch (numbers.codePointAt((numbers.length() - 1) - i)) {
                case '0' -> 0;
                case '1' -> 1;
                default -> throw new TomlParsingException("Binairy string contains non hex characters");
            };
            total += scalar * base;
        }
        return total;
    }

}
