package buffer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class CellAttributesTest {

    @Test
    void testConstructorWithValidParameters() {
        Color fg = Color.RED;
        Color bg = Color.WHITE;
        Set<Style> styles = EnumSet.of(Style.BOLD, Style.ITALIC);

        CellAttributes attributes = new CellAttributes(fg, bg, styles);

        assertEquals(fg, attributes.getForeground());
        assertEquals(bg, attributes.getBackground());
        assertEquals(styles, attributes.getStyles());
    }

    @Test
    void testConstructorWithEmptyStyles() {
        Color fg = Color.BLACK;
        Color bg = Color.WHITE;
        Set<Style> emptyStyles = Collections.emptySet();

        CellAttributes attributes = new CellAttributes(fg, bg, emptyStyles);

        assertEquals(fg, attributes.getForeground());
        assertEquals(bg, attributes.getBackground());
        assertTrue(attributes.getStyles().isEmpty());
    }

    @Test
    void testConstructorWithNullForegroundThrowsException() {
        Color bg = Color.WHITE;
        Set<Style> styles = Collections.emptySet();

        assertThrows(NullPointerException.class, () -> {
            new CellAttributes(null, bg, styles);
        });
    }

    @Test
    void testConstructorWithNullBackgroundThrowsException() {
        Color fg = Color.RED;
        Set<Style> styles = Collections.emptySet();

        assertThrows(NullPointerException.class, () -> {
            new CellAttributes(fg, null, styles);
        });
    }

    @Test
    void testDefaultConstant() {
        CellAttributes defaultAttrs = CellAttributes.DEFAULT;

        assertEquals(Color.defaultForegroundColor(), defaultAttrs.getForeground());
        assertEquals(Color.defaultBackgroundColor(), defaultAttrs.getBackground());
        assertTrue(defaultAttrs.getStyles().isEmpty());
    }

    @Test
    void testGettersReturnCorrectValues() {
        Color fg = Color.BRIGHT_BLUE;
        Color bg = Color.YELLOW;
        Set<Style> styles = EnumSet.of(Style.UNDERLINE);

        CellAttributes attributes = new CellAttributes(fg, bg, styles);

        assertEquals(fg, attributes.getForeground());
        assertEquals(bg, attributes.getBackground());
        assertEquals(styles, attributes.getStyles());
    }

    @Test
    void testStylesSetIsUnmodifiable() {
        Color fg = Color.GREEN;
        Color bg = Color.BLACK;
        Set<Style> styles = EnumSet.of(Style.BOLD);

        CellAttributes attributes = new CellAttributes(fg, bg, styles);
        Set<Style> returnedStyles = attributes.getStyles();

        // Should throw UnsupportedOperationException when trying to modify
        assertThrows(UnsupportedOperationException.class, () -> {
            returnedStyles.add(Style.ITALIC);
        });
    }

    @Test
    void testEqualsAndHashCode() {
        Color fg = Color.RED;
        Color bg = Color.WHITE;
        Set<Style> styles = EnumSet.of(Style.BOLD);

        CellAttributes attr1 = new CellAttributes(fg, bg, styles);
        CellAttributes attr2 = new CellAttributes(fg, bg, styles);
        CellAttributes attr3 = new CellAttributes(Color.BLUE, bg, styles);

        // Test equals
        assertEquals(attr1, attr2);
        assertNotEquals(attr1, attr3);
        assertEquals(attr1, attr1); // reflexive

        // Test hashCode consistency
        assertEquals(attr1.hashCode(), attr2.hashCode());
    }

    @Test
    void testEqualsWithDifferentForeground() {
        Set<Style> styles = Collections.emptySet();

        CellAttributes attr1 = new CellAttributes(Color.RED, Color.WHITE, styles);
        CellAttributes attr2 = new CellAttributes(Color.BLUE, Color.WHITE, styles);

        assertNotEquals(attr1, attr2);
    }

    @Test
    void testEqualsWithDifferentBackground() {
        Set<Style> styles = Collections.emptySet();

        CellAttributes attr1 = new CellAttributes(Color.RED, Color.WHITE, styles);
        CellAttributes attr2 = new CellAttributes(Color.RED, Color.BLACK, styles);

        assertNotEquals(attr1, attr2);
    }

    @Test
    void testEqualsWithDifferentStyles() {
        Color fg = Color.RED;
        Color bg = Color.WHITE;

        CellAttributes attr1 = new CellAttributes(fg, bg, EnumSet.of(Style.BOLD));
        CellAttributes attr2 = new CellAttributes(fg, bg, EnumSet.of(Style.ITALIC));

        assertNotEquals(attr1, attr2);
    }

    @Test
    void testToString() {
        Color fg = Color.RED;
        Color bg = Color.WHITE;
        Set<Style> styles = EnumSet.of(Style.BOLD);

        CellAttributes attributes = new CellAttributes(fg, bg, styles);
        String result = attributes.toString();

        assertTrue(result.contains("CellAttributes"));
        assertTrue(result.contains("fg="));
        assertTrue(result.contains("bg="));
        assertTrue(result.contains("styles="));
    }

    @Test
    void testToStringWithEmptyStyles() {
        CellAttributes attributes = CellAttributes.DEFAULT;
        String result = attributes.toString();

        assertTrue(result.contains("CellAttributes"));
        assertTrue(result.contains("styles=[]"));
    }

    @Test
    void testMultipleStyles() {
        Color fg = Color.GREEN;
        Color bg = Color.BLACK;
        Set<Style> styles = EnumSet.of(Style.BOLD, Style.ITALIC, Style.UNDERLINE);

        CellAttributes attributes = new CellAttributes(fg, bg, styles);

        assertEquals(styles, attributes.getStyles());
        assertTrue(attributes.getStyles().contains(Style.BOLD));
        assertTrue(attributes.getStyles().contains(Style.ITALIC));
        assertTrue(attributes.getStyles().contains(Style.UNDERLINE));
    }
}