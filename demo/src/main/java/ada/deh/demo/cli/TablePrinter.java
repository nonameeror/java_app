package ada.deh.demo.cli;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Helper untuk merender dan mencetak tabel ASCII di CLI secara rapi dan sejajar otomatis.
 */
public class TablePrinter {

    public enum Alignment {
        LEFT,
        RIGHT
    }

    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_RESET = "\u001B[0m";
    public static final int DEFAULT_MAX_NAME_LENGTH = 25;

    private static final Pattern ANSI_PATTERN = Pattern.compile("\\u001B\\[[;\\d]*m");

    private final List<String> headers;
    private final List<Alignment> alignments;
    private final List<List<String>> rows = new ArrayList<>();

    public TablePrinter(List<String> headers, List<Alignment> alignments) {
        if (headers == null || headers.isEmpty()) {
            throw new IllegalArgumentException("Header tabel tidak boleh kosong.");
        }
        if (alignments == null || alignments.size() != headers.size()) {
            throw new IllegalArgumentException("Jumlah alignment harus sama dengan jumlah header.");
        }
        this.headers = headers.stream().map(TablePrinter::sanitize).toList();
        this.alignments = List.copyOf(alignments);
    }

    public static TablePrinter of(String[] headers, Alignment[] alignments) {
        return new TablePrinter(Arrays.asList(headers), Arrays.asList(alignments));
    }

    public TablePrinter addRow(Object... values) {
        if (values == null || values.length != headers.size()) {
            throw new IllegalArgumentException("Jumlah kolom baris (" + (values == null ? 0 : values.length)
                    + ") harus sama dengan jumlah header (" + headers.size() + ").");
        }
        List<String> row = new ArrayList<>(values.length);
        for (Object value : values) {
            row.add(sanitize(value == null ? "-" : String.valueOf(value)));
        }
        rows.add(row);
        return this;
    }

    /**
     * Memotong teks jika melebihi panjang maksimal dan mengakhirinya dengan "...".
     */
    public static String truncate(String text, int maxLength) {
        String clean = sanitize(text);
        if (clean.length() <= maxLength) {
            return clean;
        }
        if (maxLength <= 3) {
            return clean.substring(0, Math.max(0, maxLength));
        }
        return clean.substring(0, maxLength - 3) + "...";
    }

    public static String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value.trim();
    }

    /**
     * Memformat angka stok dengan tanda '*' dan warna merah ANSI jika stok <= minStok.
     */
    public static String formatStock(int stok, int minStok) {
        if (stok <= minStok) {
            return ANSI_RED + stok + "*" + ANSI_RESET;
        }
        return String.valueOf(stok);
    }

    /**
     * Menghitung panjang karakter yang terlihat (mengabaikan kode warna ANSI).
     */
    public static int visibleLength(String text) {
        if (text == null) {
            return 0;
        }
        return ANSI_PATTERN.matcher(text).replaceAll("").length();
    }

    /**
     * Merender seluruh tabel ASCII sebagai String.
     */
    public String render() {
        int colCount = headers.size();
        int[] colWidths = new int[colCount];

        for (int i = 0; i < colCount; i++) {
            colWidths[i] = visibleLength(headers.get(i));
        }
        for (List<String> row : rows) {
            for (int i = 0; i < colCount; i++) {
                colWidths[i] = Math.max(colWidths[i], visibleLength(row.get(i)));
            }
        }

        String border = buildBorder(colWidths);
        StringBuilder sb = new StringBuilder();
        sb.append(border).append(System.lineSeparator());
        sb.append(buildRow(headers, colWidths)).append(System.lineSeparator());
        sb.append(border).append(System.lineSeparator());

        for (List<String> row : rows) {
            sb.append(buildRow(row, colWidths)).append(System.lineSeparator());
        }

        sb.append(border).append(System.lineSeparator());
        return sb.toString();
    }

    /**
     * Mencetak tabel ke System.out dengan awalan baris kosong opsional agar rapi.
     */
    public void print() {
        System.out.print(render());
    }

    private String buildBorder(int[] colWidths) {
        StringBuilder sb = new StringBuilder("+");
        for (int width : colWidths) {
            sb.append("-".repeat(width + 2)).append("+");
        }
        return sb.toString();
    }

    private String buildRow(List<String> cells, int[] colWidths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < colWidths.length; i++) {
            sb.append(" ")
              .append(padCell(cells.get(i), colWidths[i], alignments.get(i)))
              .append(" |");
        }
        return sb.toString();
    }

    private String padCell(String value, int width, Alignment alignment) {
        int visibleLen = visibleLength(value);
        int padding = Math.max(0, width - visibleLen);
        if (padding == 0) {
            return value;
        }
        String spaces = " ".repeat(padding);
        if (alignment == Alignment.RIGHT) {
            return spaces + value;
        }
        return value + spaces;
    }

    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ');
    }
}
