package buffer;

import java.util.Collections;

// just for testing things manually :)
// try it out!
public class Main {

    public static void main(String[] args) {
        demo1_basicWriteAndScroll();
        demo2_insertAndCascade();
        demo3_attributes();
        demo4_wideCharacters();
        demo5_resize();
    }

    // Demo 1: basic write, wrapping, and scrollback
    private static void demo1_basicWriteAndScroll() {
        System.out.println("=== Demo 1: write, wrap, scroll ===");

        TerminalBuffer buf = new TerminalBuffer(20, 3, 10);

        // Fill all 3 rows — the 4th write will trigger a scroll
        buf.write("Row 0               "); // exactly 20 chars
        buf.write("Row 1               ");
        buf.write("Row 2               ");

        System.out.println("Screen before scroll:");
        System.out.println(buf.getScreenText());

        // Writing on the last row at the right edge scrolls the screen up
        buf.setCursor(0, 2);
        buf.write("Row 3               ");

        System.out.println("\nScreen after scroll (Row 0 moved to scrollback):");
        System.out.println(buf.getScreenText());

        System.out.println("\nFull buffer including scrollback:");
        System.out.println(buf.getAllText());

        System.out.println("Scrollback size: " + buf.getScrollbackSize()); // 1
        System.out.println();
    }

    // Demo 2: insert shifts existing characters right
    private static void demo2_insertAndCascade() {
        System.out.println("=== Demo 2: insert and cascade ===");

        TerminalBuffer buf = new TerminalBuffer(10, 3, 10);

        // Write a full line
        buf.setCursor(0, 0);
        buf.write("ABCDEFGHIJ"); // fills row 0 exactly

        System.out.println("Before insert: " + buf.getScreenLine(0).getText());

        // Insert at col 0 — 'J' gets pushed off the right edge and cascades to row 1
        buf.setCursor(0, 0);
        buf.insert("Z");

        System.out.println("After insert 'Z' at col 0:");
        System.out.println("  Row 0: " + buf.getScreenLine(0).getText()); // ZABCDEFGHI
        System.out.println("  Row 1: " + buf.getScreenLine(1).getText()); // J
        System.out.println();
    }

    // Demo 3: attributes — colors and styles
    private static void demo3_attributes() {
        System.out.println("=== Demo 3: attributes ===");

        TerminalBuffer buf = new TerminalBuffer(20, 3, 10);

        // Write with red bold text
        buf.setAttributes(new CellAttributes(Color.RED, Color.defaultBackgroundColor(), Collections.singleton(Style.BOLD)));
        buf.write("Hello");

        // Switch to default and write more
        buf.setAttributes(CellAttributes.DEFAULT);
        buf.write(" World");

        // Inspect attributes on individual cells
        System.out.println("Cell 0 attributes: " + buf.getScreenLine(0).getCell(0).getAttributes());
        System.out.println("Cell 6 attributes: " + buf.getScreenLine(0).getCell(6).getAttributes());

        // Fill a line with dashes using cyan color
        buf.setAttributes(new CellAttributes(Color.CYAN, Color.defaultBackgroundColor(), Collections.emptySet()));
        buf.setCursor(0, 1);
        buf.fillLine('-');

        System.out.println("Row 1 cell 0 color: " + buf.getScreenLine(1).getCell(0).getAttributes().getForeground());
        System.out.println();
    }

    // Demo 4: wide characters
    private static void demo4_wideCharacters() {
        System.out.println("=== Demo 4: wide characters ===");

        TerminalBuffer buf = new TerminalBuffer(10, 3, 10);

        // CJK characters occupy 2 columns each
        char cjk1 = '\u4E2D'; // 中
        char cjk2 = '\u6587'; // 文

        buf.setCursor(0, 0);
        buf.write("" + cjk1 + cjk2 + "AB");

        // Cursor should be at col 6 (2+2+1+1)
        System.out.println("Cursor after writing 中文AB: col=" + buf.getCursorCol());

        System.out.println("Col 0: '" + buf.getScreenLine(0).getCell(0).getCharacter() + "' width=" + buf.getScreenLine(0).getCell(0).getCellWidth());
        System.out.println("Col 1: isPlaceholder=" + buf.getScreenLine(0).getCell(1).isWidePlaceholder());
        System.out.println("Col 2: '" + buf.getScreenLine(0).getCell(2).getCharacter() + "' width=" + buf.getScreenLine(0).getCell(2).getCellWidth());
        System.out.println("Col 3: isPlaceholder=" + buf.getScreenLine(0).getCell(3).isWidePlaceholder());
        System.out.println("Col 4: '" + buf.getScreenLine(0).getCell(4).getCharacter() + "'");
        System.out.println("Col 5: '" + buf.getScreenLine(0).getCell(5).getCharacter() + "'");

        // Wide char at the last column — should wrap to next line
        buf.setCursor(9, 0);
        buf.write(String.valueOf(cjk1));
        System.out.println("\nWide char at last col — col 9 after write: '" + buf.getScreenLine(0).getCell(9).getCharacter() + "' (should be blank)");
        System.out.println("Row 1 col 0 after wrap: '" + buf.getScreenLine(1).getCell(0).getCharacter() + "' (should be 中)");
        System.out.println();
    }

    // Demo 5: resize
    private static void demo5_resize() {
        System.out.println("=== Demo 5: resize ===");

        TerminalBuffer buf = new TerminalBuffer(10, 3, 10);

        buf.setCursor(0, 0);
        buf.write("Hello");
        buf.setCursor(0, 1);
        buf.write("World");

        System.out.println("Before resize (10x3):");
        System.out.println(buf.getScreenText());

        // Grow wider — content preserved, new cols are blank
        buf.resize(15, 3);
        System.out.println("After resize to 15x3:");
        System.out.println(buf.getScreenText());
        System.out.println("Width: " + buf.getWidth()); // 15

        // Shrink narrower — content truncated
        buf.resize(3, 3);
        System.out.println("After resize to 3x3 (truncated):");
        System.out.println(buf.getScreenText());

        // Shrink height — bottom rows removed
        buf.resize(10, 3);
        buf.setCursor(0, 0); buf.write("FIRST     ");
        buf.setCursor(0, 1); buf.write("SECOND    ");
        buf.setCursor(0, 2); buf.write("THIRD     ");
        buf.resize(10, 1);
        System.out.println("After resize to height 1 (only first row kept):");
        System.out.println(buf.getScreenText());
        System.out.println();
    }
}