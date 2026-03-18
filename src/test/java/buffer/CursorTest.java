package buffer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Cursor tests extracted from TerminalBufferTest for better readability.
 */
@DisplayName("Cursor operations")
class CursorTest {

    private TerminalBuffer buf;

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(80, 24, 100);
    }

    @Test
    @DisplayName("Cursor starts at top-left (0, 0)")
    void initialPosition() {
        assertEquals(0, buf.getCursorCol());
        assertEquals(0, buf.getCursorRow());
    }

    @Test
    @DisplayName("setCursor moves to the given position")
    void setCursor() {
        buf.setCursor(10, 5);
        assertEquals(10, buf.getCursorCol());
        assertEquals(5,  buf.getCursorRow());
    }

    @Test
    @DisplayName("setCursor clamps col to 0 when given a negative value")
    void setCursorClampsColNegative() {
        buf.setCursor(-5, 0);
        assertEquals(0, buf.getCursorCol());
    }

    @Test
    @DisplayName("setCursor clamps col to width-1 when given a value beyond the screen")
    void setCursorClampsColBeyondWidth() {
        buf.setCursor(999, 0);
        assertEquals(buf.getWidth() - 1, buf.getCursorCol());
    }

    @Test
    @DisplayName("setCursor clamps row to 0 when given a negative value")
    void setCursorClampsRowNegative() {
        buf.setCursor(0, -3);
        assertEquals(0, buf.getCursorRow());
    }

    @Test
    @DisplayName("setCursor clamps row to height-1 when given a value beyond the screen")
    void setCursorClampsRowBeyondHeight() {
        buf.setCursor(0, 999);
        assertEquals(buf.getHeight() - 1, buf.getCursorRow());
    }

    @Test
    @DisplayName("moveCursorUp moves the cursor up by N rows")
    void moveCursorUp() {
        buf.setCursor(0, 10);
        buf.moveCursorUp(3);
        assertEquals(7, buf.getCursorRow());
    }

    @Test
    @DisplayName("moveCursorUp stops at row 0 — does not go negative")
    void moveCursorUpClampsAtTop() {
        buf.setCursor(0, 2);
        buf.moveCursorUp(10);
        assertEquals(0, buf.getCursorRow());
    }

    @Test
    @DisplayName("moveCursorUp by 0 does not move the cursor")
    void moveCursorUpByZero() {
        buf.setCursor(0, 5);
        buf.moveCursorUp(0);
        assertEquals(5, buf.getCursorRow());
    }

    @Test
    @DisplayName("moveCursorDown moves the cursor down by N rows")
    void moveCursorDown() {
        buf.setCursor(0, 5);
        buf.moveCursorDown(4);
        assertEquals(9, buf.getCursorRow());
    }

    @Test
    @DisplayName("moveCursorDown stops at height-1 — does not go below screen")
    void moveCursorDownClampsAtBottom() {
        buf.setCursor(0, 20);
        buf.moveCursorDown(100);
        assertEquals(buf.getHeight() - 1, buf.getCursorRow());
    }

    @Test
    @DisplayName("moveCursorLeft moves the cursor left by N columns")
    void moveCursorLeft() {
        buf.setCursor(10, 0);
        buf.moveCursorLeft(3);
        assertEquals(7, buf.getCursorCol());
    }

    @Test
    @DisplayName("moveCursorLeft stops at col 0 — does not go negative")
    void moveCursorLeftClampsAtLeftEdge() {
        buf.setCursor(2, 0);
        buf.moveCursorLeft(10);
        assertEquals(0, buf.getCursorCol());
    }

    @Test
    @DisplayName("moveCursorRight moves the cursor right by N columns")
    void moveCursorRight() {
        buf.setCursor(5, 0);
        buf.moveCursorRight(4);
        assertEquals(9, buf.getCursorCol());
    }

    @Test
    @DisplayName("moveCursorRight stops at width-1 — does not go past screen")
    void moveCursorRightClampsAtRightEdge() {
        buf.setCursor(78, 0);
        buf.moveCursorRight(100);
        assertEquals(buf.getWidth() - 1, buf.getCursorCol());
    }

    @Test
    @DisplayName("Cursor row and col are independent — moving one does not affect the other")
    void rowAndColAreIndependent() {
        buf.setCursor(10, 5);
        buf.moveCursorUp(3);
        assertEquals(10, buf.getCursorCol());  // col unchanged
        assertEquals(2,  buf.getCursorRow());

        buf.moveCursorRight(5);
        assertEquals(15, buf.getCursorCol());
        assertEquals(2,  buf.getCursorRow()); // row unchanged
    }
}