package buffer;

/**
 * Represents a color using a hexadecimal RGB value.
 * Provides a set of predefined color constants as well as methods for default colors.
 * Immutable by design with built-in equality and hash code support.
 */
public class Color {

    private final String value;

    public Color(String value) {
        this.value = value != null ? value : defaultForegroundColor().getValue();
    }

    public String getValue() {
        return value;
    }

    public  static Color defaultForegroundColor() { return BLACK; }
    public  static Color defaultBackgroundColor() { return WHITE; }

    public static final Color BLACK   = new Color("000000");
    public static final Color RED     = new Color("800000");
    public static final Color GREEN   = new Color("008000");
    public static final Color YELLOW  = new Color("808000");
    public static final Color BLUE    = new Color("000080");
    public static final Color MAGENTA = new Color("800080");
    public static final Color CYAN    = new Color("008080");
    public static final Color WHITE   = new Color("C0C0C0");

    public static final Color BRIGHT_BLACK   = new Color("808080");
    public static final Color BRIGHT_RED     = new Color("FF0000");
    public static final Color BRIGHT_GREEN   = new Color("00FF00");
    public static final Color BRIGHT_YELLOW  = new Color("FFFF00");
    public static final Color BRIGHT_BLUE    = new Color("0000FF");
    public static final Color BRIGHT_MAGENTA = new Color("FF00FF");
    public static final Color BRIGHT_CYAN    = new Color("00FFFF");
    public static final Color BRIGHT_WHITE   = new Color("FFFFFF");

    @Override
    public String toString() {
        return "Color(#" + value + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Color)) return false;
        return java.util.Objects.equals(value, ((Color) o).value);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(value);
    }
}
