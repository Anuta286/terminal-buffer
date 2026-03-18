package buffer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Write tests extracted from TerminalBufferTest for better readability.
 */
@DisplayName("Write operation")
class WriteTest {

    private TerminalBuffer buf;

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(10, 5, 100);
    }

    @Test
    @DisplayName("Writing a string places characters starting at the cursor position")
    void writePlacesCharactersAtCursor() {
        buf.setCursor(2, 1);
        buf.write("Hi");
        assertEquals('H', buf.getScreenLine(1).getCell(2).getCharacter());
        assertEquals('i', buf.getScreenLine(1).getCell(3).getCharacter());
    }

    @Test
    @DisplayName("Writing advances the cursor to the column after the last character")
    void writeAdvancesCursor() {
        buf.setCursor(0, 0);
        buf.write("Hello");
        assertEquals(5, buf.getCursorCol());
        assertEquals(0, buf.getCursorRow());
    }

    @Test
    @DisplayName("Writing an empty string is a no-op")
    void writeEmptyStringIsNoOp() {
        buf.setCursor(3, 2);
        buf.write("");
        assertEquals(3, buf.getCursorCol());
        assertEquals(2, buf.getCursorRow());
    }

    @Test
    @DisplayName("Writing null is a no-op")
    void writeNullIsNoOp() {
        buf.setCursor(3, 2);
        buf.write(null);
        assertEquals(3, buf.getCursorCol());
        assertEquals(2, buf.getCursorRow());
    }

    @Test
    @DisplayName("Writing overwrites existing cell content")
    void writeOverwritesExistingContent() {
        buf.setCursor(0, 0);
        buf.write("AAAAA");
        buf.setCursor(1, 0);
        buf.write("BB");
        assertEquals('A', buf.getScreenLine(0).getCell(0).getCharacter());
        assertEquals('B', buf.getScreenLine(0).getCell(1).getCharacter());
        assertEquals('B', buf.getScreenLine(0).getCell(2).getCharacter());
        assertEquals('A', buf.getScreenLine(0).getCell(3).getCharacter());
    }

    @Test
    @DisplayName("Characters are written with the current attributes")
    void writeUsesCurrentAttributes() {
        CellAttributes attrs = new CellAttributes(Color.RED, Color.BLUE, EnumSet.of(Style.BOLD));
        buf.setAttributes(attrs);
        buf.write("X");
        CellAttributes written = buf.getScreenLine(0).getCell(0).getAttributes();
        assertEquals(attrs, written);
    }

    @Test
    @DisplayName("Changing attributes mid-write affects only subsequent characters")
    void writeAttributesApplyPerCharacter() {
        buf.setAttributes(new CellAttributes(Color.RED, Color.defaultBackgroundColor(), Collections.emptySet()));
        buf.write("A");
        buf.setAttributes(new CellAttributes(Color.BLUE, Color.defaultBackgroundColor(), Collections.emptySet()));
        buf.write("B");

        assertEquals(Color.RED,  buf.getScreenLine(0).getCell(0).getAttributes().getForeground());
        assertEquals(Color.BLUE, buf.getScreenLine(0).getCell(1).getAttributes().getForeground());
    }

    @Test
    @DisplayName("Writing past the right edge wraps to the next line")
    void writeWrapsToNextLine() {
        // buf is 10 wide; write 11 chars starting at col 0
        buf.setCursor(0, 0);
        buf.write("AAAAAAAAAAB"); // 10 A's fill row 0, B wraps to row 1 col 0
        assertEquals('B', buf.getScreenLine(1).getCell(0).getCharacter());
        assertEquals(1, buf.getCursorCol());
        assertEquals(1, buf.getCursorRow());
    }

    @Test
    @DisplayName("Cursor lands at col 0 of next row after filling a line exactly")
    void cursorPositionAfterFillingLine() {
        buf.setCursor(0, 0);
        buf.write("AAAAAAAAAA"); // exactly 10 chars = fills row 0
        // after the last char the cursor wraps: col=0, row=1
        assertEquals(0, buf.getCursorCol());
        assertEquals(1, buf.getCursorRow());
    }


    @Test
    @DisplayName("Writing on the last row at the right edge triggers a scroll")
    void writeOnLastRowScrolls() {
        // Fill all 5 rows then write one more character
        buf.setCursor(0, 0);
        buf.write(Testutils.repeatString("A", 50)); // fills entire screen, cursor wraps and scrolls
        assertEquals(1, buf.getScrollbackSize()); // one line scrolled off
    }

    @Test
    @DisplayName("After scrolling, the top screen line contains what was on row 1")
    void writeScrollPreservesContent() {
        // Write a distinct string on row 0 and row 1
        buf.setCursor(0, 0);
        buf.write("FIRST     "); // row 0 — exactly 10 chars
        buf.write("SECOND    "); // row 1 — exactly 10 chars

        // Now force a scroll by filling up to and past the last row
        buf.setCursor(0, 4);
        buf.write(Testutils.repeatString("A", 10)); // fills last row, triggers scroll

        // "FIRST" should now be in scrollback, "SECOND" should be on screen row 0
        assertEquals("SECOND", buf.getScreenLine(0).getText());
        assertEquals(1, buf.getScrollbackSize());
    }

    @Test
    @DisplayName("Scrollback does not grow beyond maxScrollback")
    void scrollbackRespectsMaxSize() {
        TerminalBuffer small = new TerminalBuffer(10, 2, 3);
        // Each full line write followed by a wrap triggers a scroll
        for (int i = 0; i < 10; i++) {
            small.setCursor(0, 1);
            small.write(Testutils.repeatString("A", 10)); // fills last row, scrolls
        }
        assertEquals(3, small.getScrollbackSize());
    }
}