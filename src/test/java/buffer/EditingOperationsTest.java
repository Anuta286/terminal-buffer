package buffer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Fill, clear and insertEmptyLine operations")
class EditingOperationsTest {

    private TerminalBuffer buf;

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(10, 5, 100);
    }

    @Test
    @DisplayName("fillLine fills every cell on the cursor row with the given character")
    void fillLineWritesCharacterToEveryCell() {
        buf.setCursor(0, 2);
        buf.fillLine('-');
        for (int col = 0; col < buf.getWidth(); col++) {
            assertEquals('-', buf.getScreenLine(2).getCell(col).getCharacter());
        }
    }

    @Test
    @DisplayName("fillLine uses the current attributes")
    void fillLineUsesCurrentAttributes() {
        CellAttributes attrs = new CellAttributes(Color.RED, Color.defaultBackgroundColor(), Collections.emptySet());
        buf.setAttributes(attrs);
        buf.setCursor(0, 1);
        buf.fillLine('=');
        assertEquals(attrs, buf.getScreenLine(1).getCell(0).getAttributes());
        assertEquals(attrs, buf.getScreenLine(1).getCell(9).getAttributes());
    }

    @Test
    @DisplayName("fillLine only affects the cursor row — other rows are unchanged")
    void fillLineDoesNotAffectOtherRows() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        buf.setCursor(0, 1);
        buf.fillLine('X');
        assertEquals("HELLO", buf.getScreenLine(0).getText());
    }

    @Test
    @DisplayName("fillLine does not move the cursor")
    void fillLineDoesNotMoveCursor() {
        buf.setCursor(3, 2);
        buf.fillLine('-');
        assertEquals(3, buf.getCursorCol());
        assertEquals(2, buf.getCursorRow());
    }

    @Test
    @DisplayName("insertEmptyLine adds a blank line at the bottom of the screen")
    void insertEmptyLineAddsBlankLineAtBottom() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        buf.insertEmptyLine();
        assertEquals("", buf.getScreenLine(buf.getHeight() - 1).getText());
    }

    @Test
    @DisplayName("insertEmptyLine pushes the top screen line into scrollback")
    void insertEmptyLinePushesContentToScrollback() {
        int scrollBefore = buf.getScrollbackSize();
        buf.insertEmptyLine();
        assertEquals(scrollBefore + 1, buf.getScrollbackSize());
    }

    @Test
    @DisplayName("insertEmptyLine shifts screen rows up by one")
    void insertEmptyLineShiftsScreenUp() {
        buf.setCursor(0, 0);
        buf.write("FIRST     ");
        buf.write("SECOND    ");
        buf.insertEmptyLine();
        assertEquals("SECOND", buf.getScreenLine(0).getText());
    }

    @Test
    @DisplayName("clearScreen blanks every cell on the screen")
    void clearScreenBlanksAllCells() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        buf.clearScreen();
        assertEquals("", buf.getScreenLine(0).getText());
    }

    @Test
    @DisplayName("clearScreen does not affect scrollback")
    void clearScreenPreservesScrollback() {
        buf.insertEmptyLine();
        buf.insertEmptyLine();
        int scrollSizeBefore = buf.getScrollbackSize();
        buf.clearScreen();
        assertEquals(scrollSizeBefore, buf.getScrollbackSize());
    }

    @Test
    @DisplayName("clearScreenAndScrollback blanks the screen and empties scrollback")
    void clearAllBlanksEverything() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        buf.insertEmptyLine();
        buf.clearScreenAndScrollback();
        assertEquals("", buf.getScreenLine(0).getText());
        assertEquals(0, buf.getScrollbackSize());
    }
}