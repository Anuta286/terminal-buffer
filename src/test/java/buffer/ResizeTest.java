package buffer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Resize")
class ResizeTest {

    private TerminalBuffer buf;

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(10, 5, 100);
    }

    @Test
    @DisplayName("resize updates width and height")
    void resizeUpdatesDimensions() {
        buf.resize(20, 10);
        assertEquals(20, buf.getWidth());
        assertEquals(10, buf.getHeight());
    }

    @Test
    @DisplayName("resize to wider width pads lines with empty cells")
    void resizeWiderPadsLines() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        buf.resize(20, 5);
        assertEquals("HELLO", buf.getScreenLine(0).getText());
        assertEquals(20, buf.getScreenLine(0).getWidth());
    }

    @Test
    @DisplayName("resize to narrower width truncates lines")
    void resizeNarrowerTruncatesLines() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        buf.resize(3, 5);
        assertEquals("HEL", buf.getScreenLine(0).getText());
    }

    @Test
    @DisplayName("resize to taller height adds blank rows at the bottom")
    void resizeTallerAddsBlankRows() {
        buf.resize(10, 8);
        assertEquals(8, buf.getHeight());
        assertEquals("", buf.getScreenLine(7).getText());
    }

    @Test
    @DisplayName("resize to shorter height removes rows from the bottom")
    void resizeShorterRemovesBottomRows() {
        buf.setCursor(0, 0);
        buf.write("FIRST     ");
        buf.setCursor(0, 1);
        buf.write("SECOND");
        buf.resize(10, 1);
        assertEquals(1, buf.getHeight());
        assertEquals("FIRST", buf.getScreenLine(0).getText());
    }

    @Test
    @DisplayName("resize clamps cursor to new bounds")
    void resizeClampsCursor() {
        buf.setCursor(9, 4);
        buf.resize(5, 3);
        assertEquals(4, buf.getCursorCol());
        assertEquals(2, buf.getCursorRow());
    }

    @Test
    @DisplayName("resize throws on non-positive dimensions")
    void resizeRejectsInvalidDimensions() {
        assertThrows(IllegalArgumentException.class, () -> buf.resize(0, 5));
        assertThrows(IllegalArgumentException.class, () -> buf.resize(5, 0));
    }

    @Test
    @DisplayName("resize does not affect scrollback")
    void resizeDoesNotAffectScrollback() {
        buf.insertEmptyLine();
        buf.insertEmptyLine();
        int scrollBefore = buf.getScrollbackSize();
        buf.resize(20, 10);
        assertEquals(scrollBefore, buf.getScrollbackSize());
    }
}