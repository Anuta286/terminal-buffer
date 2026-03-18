package buffer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TerminalBuffer construction and scrolling")
class TerminalBufferCoreTest {

    @Test
    @DisplayName("Buffer is initialized with the correct dimensions")
    void constructorSetsDimensions() {
        TerminalBuffer buf = new TerminalBuffer(80, 24, 100);
        assertEquals(80, buf.getWidth());
        assertEquals(24, buf.getHeight());
        assertEquals(100, buf.getMaxScrollback());
    }

    @Test
    @DisplayName("Scrollback is empty after construction")
    void scrollbackStartsEmpty() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        assertEquals(0, buf.getScrollbackSize());
    }

    @Test
    @DisplayName("All screen lines are blank after construction")
    void screenStartsBlank() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        for (int row = 0; row < buf.getHeight(); row++) {
            assertEquals("", buf.getScreenLine(row).getText());
        }
    }

    @Test
    @DisplayName("Constructor throws on non-positive width")
    void constructorRejectsInvalidWidth() {
        assertThrows(IllegalArgumentException.class, () -> new TerminalBuffer(0, 5, 100));
        assertThrows(IllegalArgumentException.class, () -> new TerminalBuffer(-1, 5, 100));
    }

    @Test
    @DisplayName("Constructor throws on non-positive height")
    void constructorRejectsInvalidHeight() {
        assertThrows(IllegalArgumentException.class, () -> new TerminalBuffer(10, 0, 100));
    }

    @Test
    @DisplayName("Constructor throws on negative maxScrollback")
    void constructorRejectsNegativeScrollback() {
        assertThrows(IllegalArgumentException.class, () -> new TerminalBuffer(10, 5, -1));
    }

    @Test
    @DisplayName("scrollUp moves the top screen line into scrollback")
    void scrollUpIncreasesScrollbackSize() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        buf.scrollUp();
        assertEquals(1, buf.getScrollbackSize());
    }

    @Test
    @DisplayName("scrollUp adds a blank line at the bottom of the screen")
    void scrollUpAddsBlankLineAtBottom() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        buf.getScreenLine(0).fill('A', CellAttributes.DEFAULT);
        buf.scrollUp();
        assertEquals("", buf.getScreenLine(buf.getHeight() - 1).getText());
    }

    @Test
    @DisplayName("scrollUp does not grow scrollback beyond maxScrollback")
    void scrollUpRespectsMaxScrollback() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 3);
        for (int i = 0; i < 10; i++) buf.scrollUp();
        assertEquals(3, buf.getScrollbackSize());
    }

    @Test
    @DisplayName("scrollUp with maxScrollback=0 discards lines immediately")
    void scrollUpWithZeroMaxScrollbackDiscardsLines() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 0);
        buf.scrollUp();
        assertEquals(0, buf.getScrollbackSize());
    }

    @Test
    @DisplayName("getLine resolves screen rows after scrollback")
    void getLineResolvesScreenRows() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        buf.getScreenLine(0).fill('A', CellAttributes.DEFAULT);
        // no scrollback, so logical row 0 = screen row 0
        assertEquals("AAAAAAAAAA", buf.getLine(0).getTextPadded());
    }

    @Test
    @DisplayName("getLine resolves scrollback rows before screen rows")
    void getLineResolvesScrollbackRows() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        buf.getScreenLine(0).fill('A', CellAttributes.DEFAULT);
        buf.scrollUp(); // row of A's goes to scrollback, logical row 0
        assertEquals("AAAAAAAAAA", buf.getLine(0).getTextPadded());
    }

    @Test
    @DisplayName("getLine resolves screen rows correctly after scrollback is non-empty")
    void getLineResolvesScreenAfterScrollback() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        buf.getScreenLine(0).fill('A', CellAttributes.DEFAULT);
        buf.scrollUp(); // scrollback size = 1
        buf.getScreenLine(0).fill('B', CellAttributes.DEFAULT);
        // logical row 0 = scrollback (A's), logical row 1 = screen row 0 (B's)
        assertEquals("AAAAAAAAAA", buf.getLine(0).getTextPadded());
        assertEquals("BBBBBBBBBB", buf.getLine(1).getTextPadded());
    }

    @Test
    @DisplayName("getLine throws when logical row is out of bounds")
    void getLineThrowsOutOfBounds() {
        TerminalBuffer buf = new TerminalBuffer(10, 5, 100);
        // total logical rows = 0 scrollback + 5 screen = indices 0..4
        assertThrows(IndexOutOfBoundsException.class, () -> buf.getLine(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> buf.getLine(5));
    }
}