package app.io;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class CsvUtil {
    private CsvUtil() {}

    public static void ensureFile(Path path, String headerLine) {
        try {
            Files.createDirectories(path.getParent());
            if (!Files.exists(path)) {
                Files.writeString(path, headerLine + System.lineSeparator(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new RuntimeException("Không thể tạo file: " + path, e);
        }
    }

    public static List<String[]> readAll(Path path) {
        try {
            if (!Files.exists(path)) return new ArrayList<>();
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            List<String[]> rows = new ArrayList<>();
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) continue;
                if (i == 0 && line.contains(",")) continue; // bỏ header
                rows.add(parseCsvLine(line));
            }
            return rows;
        } catch (IOException e) {
            throw new RuntimeException("Không thể đọc file: " + path, e);
        }
    }

    public static void writeAll(Path path, String headerLine, List<String[]> rows) {
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                bw.write(headerLine);
                bw.newLine();
                for (String[] r : rows) {
                    bw.write(toCsvLine(r));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Không thể ghi file: " + path, e);
        }
    }

    // CSV đơn giản: escape bằng dấu "
    private static String[] parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cur.append('"'); i++; // double quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }

    private static String toCsvLine(String[] cols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(cols[i]));
        }
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) s = "";
        boolean need = s.contains(",") || s.contains("\"") || s.contains("\n");
        String v = s.replace("\"", "\"\"");
        return need ? "\"" + v + "\"" : v;
    }
}
