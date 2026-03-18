package buffer;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable snapshot of all visual attributes that can be applied to a cell:
 * foreground color, background color, and a set of style flags.
 *
 * This is the "current pen" the buffer uses when writing characters.
 * Every Cell stores the CellAttributes that were active when it was written.
 */
public final class CellAttributes {

    public static final CellAttributes DEFAULT = new CellAttributes(
            Color.defaultForegroundColor(),
            Color.defaultBackgroundColor(),
            Collections.emptySet()
    );

    private final Color foreground;
    private final Color background;
    private final Set<Style> styles;

    public CellAttributes(Color foreground, Color background, Set<Style> styles) {
        this.foreground = Objects.requireNonNull(foreground, "foreground must not be null");
        this.background = Objects.requireNonNull(background, "background must not be null");
        this.styles = styles.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(styles));
    }

    public Color getForeground() { return foreground; }
    public Color getBackground() { return background; }
    public Set<Style> getStyles() { return styles; }

    public boolean hasStyle(Style style) { return styles.contains(style); }

    public CellAttributes withForeground(Color fg) {
        return new CellAttributes(fg, this.background, this.styles);
    }

    public CellAttributes withBackground(Color bg) {
        return new CellAttributes(this.foreground, bg, this.styles);
    }

    public CellAttributes withStyle(Style style) {
        Set<Style> next = styles.isEmpty()
                ? EnumSet.noneOf(Style.class)
                : EnumSet.copyOf(styles);
        next.add(style);
        return new CellAttributes(this.foreground, this.background, next);
    }

    public CellAttributes withoutStyle(Style style) {
        if (!styles.contains(style)) return this;
        Set<Style> next = EnumSet.copyOf(EnumSet.copyOf(styles));
        next.remove(style);
        return new CellAttributes(this.foreground, this.background, next);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CellAttributes)) return false;
        CellAttributes that = (CellAttributes) o;
        return foreground.equals(that.foreground)
                && background.equals(that.background)
                && styles.equals(that.styles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(foreground, background, styles);
    }

    @Override
    public String toString() {
        return "CellAttributes{fg=" + foreground
                + ", bg=" + background
                + ", styles=" + styles + "}";
    }
}
