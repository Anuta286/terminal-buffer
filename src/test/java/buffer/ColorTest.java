package buffer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ColorTest {

    @Test
    void testConstructorWithValidValue() {
        Color color = new Color("FF0000");
        assertEquals("FF0000", color.getValue());
    }

    @Test
    void testConstructorWithNullValue() {
        Color color = new Color(null);
        assertEquals("000000", color.getValue()); // Should default to BLACK
    }

    @Test
    void testGetValue() {
        Color color = new Color("123456");
        assertEquals("123456", color.getValue());
    }

    @Test
    void testDefaultForegroundColor() {
        Color defaultColor = Color.defaultForegroundColor();
        assertEquals("000000", defaultColor.getValue());
        assertSame(Color.BLACK, defaultColor);
    }

    @Test
    void testDefaultBackgroundColor() {
        Color defaultColor = Color.defaultBackgroundColor();
        assertEquals("C0C0C0", defaultColor.getValue());
        assertSame(Color.WHITE, defaultColor);
    }

    @Test
    void testPredefinedColors() {
        assertEquals("000000", Color.BLACK.getValue());
        assertEquals("800000", Color.RED.getValue());
        assertEquals("008000", Color.GREEN.getValue());
        assertEquals("808000", Color.YELLOW.getValue());
        assertEquals("000080", Color.BLUE.getValue());
        assertEquals("800080", Color.MAGENTA.getValue());
        assertEquals("008080", Color.CYAN.getValue());
        assertEquals("C0C0C0", Color.WHITE.getValue());
    }

    @Test
    void testBrightPredefinedColors() {
        assertEquals("808080", Color.BRIGHT_BLACK.getValue());
        assertEquals("FF0000", Color.BRIGHT_RED.getValue());
        assertEquals("00FF00", Color.BRIGHT_GREEN.getValue());
        assertEquals("FFFF00", Color.BRIGHT_YELLOW.getValue());
        assertEquals("0000FF", Color.BRIGHT_BLUE.getValue());
        assertEquals("FF00FF", Color.BRIGHT_MAGENTA.getValue());
        assertEquals("00FFFF", Color.BRIGHT_CYAN.getValue());
        assertEquals("FFFFFF", Color.BRIGHT_WHITE.getValue());
    }

    @Test
    void testToString() {
        Color color = new Color("ABCDEF");
        assertEquals("Color(#ABCDEF)", color.toString());
    }

    @Test
    void testToStringWithPredefinedColor() {
        assertEquals("Color(#FF0000)", Color.BRIGHT_RED.toString());
    }


    @Test
    void testEquals_SameValues_ShouldBeEqual() {
        Color color1 = new Color("FF0000");
        Color color2 = new Color("FF0000");

        assertEquals(color1, color2);
    }

    @Test
    void testEquals_DifferentValues_ShouldNotBeEqual() {
        Color color1 = new Color("FF0000");
        Color color2 = new Color("00FF00");

        assertNotEquals(color1, color2);
    }

    @Test
    void testHashCode_EqualObjects_ShouldHaveSameHashCode() {
        Color color1 = new Color("FF0000");
        Color color2 = new Color("FF0000");

        assertEquals(color1.hashCode(), color2.hashCode());
    }

    @Test
    void testEquals_WithPredefinedColor_ShouldBeEqual() {
        Color red1 = new Color("800000");

        assertEquals(Color.RED, red1);
    }
}