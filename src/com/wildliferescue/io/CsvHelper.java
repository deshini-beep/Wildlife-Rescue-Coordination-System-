package com.wildliferescue.io;

import com.wildliferescue.exception.InvalidDataException;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


public final class CsvHelper {

    public static final String LIST_SEPARATOR = ";";


    private CsvHelper() {
    }


    // Reading and writing whole lines

    public static List<String> parseLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (insideQuotes) {
                if (c == '"') {
                    boolean nextIsQuote = i + 1 < line.length() && line.charAt(i + 1) == '"';
                    if (nextIsQuote) {
                        current.append('"');
                        i++;
                    } else {
                        insideQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    insideQuotes = true;
                } else if (c == ',') {
                    values.add(current.toString().trim());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        values.add(current.toString().trim());
        return values;
    }


    public static String toLine(List<String> values) {
        List<String> safeValues = new ArrayList<>();
        for (String value : values) {
            safeValues.add(toCsvField(value));
        }
        return String.join(",", safeValues);
    }


    private static String toCsvField(String value) {
        if (value == null) {
            return "";
        }
        String cleaned = value.replace("\r", " ").replace("\n", " ");
        if (cleaned.contains(",") || cleaned.contains("\"")) {
            return "\"" + cleaned.replace("\"", "\"\"") + "\"";
        }
        return cleaned;
    }

    // Lists inside one value


    public static List<String> splitList(String text) {
        List<String> items = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return items;
        }
        for (String part : text.split(LIST_SEPARATOR)) {
            if (!part.isBlank()) {
                items.add(part.trim());
            }
        }
        return items;
    }


    public static String joinNames(Collection<? extends Enum<?>> values) {
        List<String> names = new ArrayList<>();
        for (Enum<?> value : values) {
            names.add(value.name());
        }
        return String.join(LIST_SEPARATOR, names);
    }


    // Converting text to numbers, true/false and dates

    public static int parseInt(String text, String fieldName) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Invalid " + fieldName + ": '" + text
                    + "' is not a whole number.", e);
        }
    }


    public static boolean parseBoolean(String text, String fieldName) {
        String cleaned = text.trim().toLowerCase();
        if (cleaned.equals("true") || cleaned.equals("yes")) {
            return true;
        }
        if (cleaned.equals("false") || cleaned.equals("no")) {
            return false;
        }
        throw new InvalidDataException("Invalid " + fieldName + ": '" + text
                + "'. Use true/false or yes/no.");
    }

    public static LocalDateTime parseDateTime(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("Invalid " + fieldName + ": '" + text
                    + "'. Expected a date-time like 2026-12-17T10:30:00.", e);
        }
    }


    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.withNano(0).toString();
    }
}