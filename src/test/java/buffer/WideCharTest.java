package buffer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Wide character handling")
class WideCharTest {

    private TerminalBuffer buf;

    private static final char WIDE = '\u4E2D'; // 中 — CJK ideograph, occupies 2 columns

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(10, 5, 100);
    }

    @Test
    @DisplayName("CharWidth returns 1 for ASCII characters")
    void charWidthNarrow() {
        assertEquals(1, CharWidth.of('A'));
        assertEquals(1, CharWidth.of(' '));
    }

    @Test
    @DisplayName("CharWidth returns 2 for CJK ideographs")
    void charWidthWide() {
        assertEquals(2, CharWidth.of(WIDE));
        assertEquals(2, CharWidth.of('\u4E00')); // start of CJK block
        assertEquals(2, CharWidth.of('\u9FFF')); // end of CJK block
    }

    @Test
    @DisplayName("Writing a wide character places it at the cursor with a placeholder in the next column")
    void writeWidePlacesCharAndPlaceholder() {
        buf.setCursor(0, 0);
        buf.write(String.valueOf(WIDE));
        assertEquals(WIDE, buf.getScreenLine(0).getCell(0).getCharacter());
        assertTrue(buf.getScreenLine(0).getCell(1).isWidePlaceholder());
    }

    @Test
    @DisplayName("Writing a wide character advances the cursor by 2")
    void writeWideAdvancesCursorByTwo() {
        buf.setCursor(0, 0);
        buf.write(String.valueOf(WIDE));
        assertEquals(2, buf.getCursorCol());
        assertEquals(0, buf.getCursorRow());
    }

    @Test
    @DisplayName("Wide character at the last column wraps to the next line")
    void writeWideAtLastColumnWraps() {
        buf.setCursor(9, 0);
        buf.write(String.valueOf(WIDE));
        assertEquals(Cell.EMPTY, buf.getScreenLine(0).getCell(9));
        assertEquals(WIDE, buf.getScreenLine(1).getCell(0).getCharacter());
        assertTrue(buf.getScreenLine(1).getCell(1).isWidePlaceholder());
    }

    @Test
    @DisplayName("cellWidth is stored correctly on the Cell")
    void cellWidthStoredOnCell() {
        buf.setCursor(0, 0);
        buf.write(String.valueOf(WIDE));
        assertEquals(2, buf.getScreenLine(0).getCell(0).getCellWidth());
    }

    @Test
    @DisplayName("Mixing wide and narrow characters positions cursor correctly")
    void mixedWideAndNarrow() {
        buf.setCursor(0, 0);
        buf.write("A" + WIDE + "B");
        assertEquals('A',  buf.getScreenLine(0).getCell(0).getCharacter());
        assertEquals(WIDE, buf.getScreenLine(0).getCell(1).getCharacter());
        assertTrue(buf.getScreenLine(0).getCell(2).isWidePlaceholder());
        assertEquals('B',  buf.getScreenLine(0).getCell(3).getCharacter());
        assertEquals(4, buf.getCursorCol());
    }
}