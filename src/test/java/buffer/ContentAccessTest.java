package buffer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Content access operations")
class ContentAccessTest {

    private TerminalBuffer buf;

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(10, 5, 100);
    }

    @Test
    @DisplayName("getChar returns the character at the given position in the screen region")
    void getCharFromScreen() {
        buf.setCursor(0, 0);
        buf.write("ABC");
        int screenStart = buf.getScrollbackSize();
        assertEquals('A', buf.getChar(0, screenStart));
        assertEquals('B', buf.getChar(1, screenStart));
        assertEquals('C', buf.getChar(2, screenStart));
    }

    @Test
    @DisplayName("getChar returns the character from the scrollback region")
    void getCharFromScrollback() {
        buf.setCursor(0, 0);
        buf.write("HELLO     ");
        buf.insertEmptyLine();
        assertEquals('H', buf.getChar(0, 0));
        assertEquals('E', buf.getChar(1, 0));
    }

    @Test
    @DisplayName("getAttrsAt returns the attributes at the given screen position")
    void getAttrsAtFromScreen() {
        CellAttributes attrs = new CellAttributes(Color.GREEN, Color.defaultBackgroundColor(), Collections.emptySet());
        buf.setAttributes(attrs);
        buf.setCursor(2, 0);
        buf.write("X");
        int screenStart = buf.getScrollbackSize();
        assertEquals(attrs, buf.getAttrsAt(2, screenStart));
    }

    @Test
    @DisplayName("getAttrsAt returns the attributes from the scrollback region")
    void getAttrsAtFromScrollback() {
        CellAttributes attrs = new CellAttributes(Color.RED, Color.defaultBackgroundColor(), Collections.emptySet());
        buf.setAttributes(attrs);
        buf.setCursor(0, 0);
        buf.write("A");
        buf.setAttributes(CellAttributes.DEFAULT);
        buf.insertEmptyLine();
        assertEquals(attrs, buf.getAttrsAt(0, 0));
    }

    @Test
    @DisplayName("getLineText returns trimmed text of a screen line")
    void getLineTextFromScreen() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        int screenStart = buf.getScrollbackSize();
        assertEquals("HELLO", buf.getLineText(screenStart));
    }

    @Test
    @DisplayName("getLineText returns trimmed text of a scrollback line")
    void getLineTextFromScrollback() {
        buf.setCursor(0, 0);
        buf.write("WORLD     ");
        buf.insertEmptyLine();
        assertEquals("WORLD", buf.getLineText(0));
    }

    @Test
    @DisplayName("getScreenText returns all screen rows joined by newlines")
    void getScreenTextJoinsRows() {
        buf.setCursor(0, 0);
        buf.write("HELLO");
        buf.setCursor(0, 1);
        buf.write("WORLD");
        String text = buf.getScreenText();
        assertTrue(text.startsWith("HELLO"));
        assertTrue(text.contains("WORLD"));
    }

    @Test
    @DisplayName("getScreenText does not include scrollback content")
    void getScreenTextExcludesScrollback() {
        buf.setCursor(0, 0);
        buf.write("SCROLLED  ");
        buf.insertEmptyLine();
        buf.setCursor(0, 0);
        buf.write("VISIBLE");
        String text = buf.getScreenText();
        assertFalse(text.contains("SCROLLED"));
        assertTrue(text.contains("VISIBLE"));
    }

    @Test
    @DisplayName("getAllText includes both scrollback and screen content")
    void getAllTextIncludesBothRegions() {
        buf.setCursor(0, 0);
        buf.write("SCROLLED  ");
        buf.insertEmptyLine();
        buf.setCursor(0, 0);
        buf.write("VISIBLE");
        String all = buf.getAllText();
        assertTrue(all.contains("SCROLLED"));
        assertTrue(all.contains("VISIBLE"));
    }

    @Test
    @DisplayName("getAllText has scrollback lines before screen lines")
    void getAllTextOrderIsScrollbackThenScreen() {
        buf.setCursor(0, 0);
        buf.write("FIRST     ");
        buf.insertEmptyLine();
        buf.setCursor(0, 0);
        buf.write("SECOND");
        String all = buf.getAllText();
        assertTrue(all.indexOf("FIRST") < all.indexOf("SECOND"));
    }
}