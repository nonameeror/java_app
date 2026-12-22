package ada.deh.demo;

import ada.deh.demo.cli.TablePrinter;
import ada.deh.demo.cli.TablePrinter.Alignment;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TablePrinterTests {

    @Test
    void rendersAlignedAsciiTableWithPaddingAndBorders() {
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "ID", "Kode", "Nama", "Kategori", "Rak", "Stok", "Min", "Satuan"},
                new Alignment[]{
                        Alignment.RIGHT, Alignment.LEFT, Alignment.LEFT, Alignment.LEFT,
                        Alignment.LEFT, Alignment.LEFT, Alignment.RIGHT, Alignment.RIGHT, Alignment.LEFT
                }
        );

        table.addRow(1, "C062FB7C", "01", "Sendok", "C0348400", "6B7038EF", 50, 10, "pcs");

        String rendered = table.render();
        List<String> lines = Arrays.asList(rendered.split("\\R"));

        assertEquals(5, lines.size());
        String expectedBorder = "+----+----------+------+--------+----------+----------+------+-----+--------+";
        assertEquals(expectedBorder, lines.get(0));
        assertEquals("| No | ID       | Kode | Nama   | Kategori | Rak      | Stok | Min | Satuan |", lines.get(1));
        assertEquals(expectedBorder, lines.get(2));
        assertEquals("|  1 | C062FB7C | 01   | Sendok | C0348400 | 6B7038EF |   50 |  10 | pcs    |", lines.get(3));
        assertEquals(expectedBorder, lines.get(4));
    }

    @Test
    void truncatesLongTextWithEllipsis() {
        String longName = "Sendok Makan Stainless Steel Premium";
        String truncated = TablePrinter.truncate(longName, 25);

        assertEquals(25, truncated.length());
        assertTrue(truncated.endsWith("..."));
        assertEquals("Sendok Makan Stainless...", truncated);
        assertEquals("Sendok", TablePrinter.truncate("Sendok", 25));
    }

    @Test
    void preservesAlignmentWhenAnsiLowStockHighlightIsPresent() {
        TablePrinter table = TablePrinter.of(
                new String[]{"No", "Nama", "Stok", "Min"},
                new Alignment[]{Alignment.RIGHT, Alignment.LEFT, Alignment.RIGHT, Alignment.RIGHT}
        );

        String normalStock = TablePrinter.formatStock(50, 10);
        String lowStock = TablePrinter.formatStock(5, 10);
        String equalStock = TablePrinter.formatStock(10, 10);

        assertEquals("50", normalStock);
        assertTrue(lowStock.contains(TablePrinter.ANSI_RED) && lowStock.contains("5*"));
        assertTrue(equalStock.contains(TablePrinter.ANSI_RED) && equalStock.contains("10*"));
        assertFalse(normalStock.contains("*"));

        table.addRow(1, "Sendok", normalStock, 10);
        table.addRow(2, "Garpu", lowStock, 10);
        table.addRow(3, "Piring", equalStock, 10);

        List<String> lines = Arrays.asList(table.render().split("\\R"));
        int expectedVisibleWidth = TablePrinter.visibleLength(lines.get(0));
        for (String line : lines) {
            assertEquals(expectedVisibleWidth, TablePrinter.visibleLength(line),
                    "Lebar terlihat setiap baris harus sama: " + line);
        }
    }
}
