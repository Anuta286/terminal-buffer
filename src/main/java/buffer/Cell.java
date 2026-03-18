package buffer;

import java.util.Objects;

/**
 * Immutable value object representing a single cell in the terminal grid.
 *
 * A cell holds:
 *   - a character (space = visually empty)
 *   - the visual attributes active when it was written
 *   - a cell width (1 for normal characters, 2 for wide characters)
 *
 * Wide characters (e.g. CJK ideographs, emoji) occupy two columns.
 * When a wide character is written, the first cell holds the character
 * with cellWidth=2, and the immediately following cell is set to
 * {@link #WIDE_PLACEHOLDER} to mark that column as occupied.
 * Rendering code should skip placeholder cells.
 */
public final class Cell {

    public static final Cell EMPTY = new Cell(' ', CellAttributes.DEFAULT, 1);

    /**
     * Sentinel cell placed in the column immediately to the right of a wide character.
     * It has no character of its own — it exists only to mark the column as occupied.
     */
    public static final Cell WIDE_PLACEHOLDER = new Cell('\0', CellAttributes.DEFAULT, 1);

    private final char character;
    private final CellAttributes attributes;
    private final int cellWidth;

    public Cell(char character, CellAttributes attributes) {
        this(character, attributes, 1);
    }

    public Cell(char character, CellAttributes attributes, int cellWidth) {
        if (cellWidth != 1 && cellWidth != 2) {
            throw new IllegalArgumentException("cellWidth must be 1 or 2, got: " + cellWidth);
        }
        this.character  = character;
        this.attributes = Objects.requireNonNull(attributes, "attributes must not be null");
        this.cellWidth  = cellWidth;
    }

    public char getCharacter()            { return character; }
    public CellAttributes getAttributes() { return attributes; }
    public int getCellWidth()             { return cellWidth; }

    public boolean isEmpty()           { return equals(EMPTY); }
    public boolean isWide()            { return cellWidth == 2; }
    public boolean isWidePlaceholder() { return equals(WIDE_PLACEHOLDER); }

    public Cell withCharacter(char c) {
        return new Cell(c, this.attributes, this.cellWidth);
    }

    public Cell withAttributes(CellAttributes attrs) {
        return new Cell(this.character, attrs, this.cellWidth);
    }

    public Cell withCellWidth(int width) {
        return new Cell(this.character, this.attributes, width);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cell)) return false;
        Cell that = (Cell) o;
        return this.character == that.character
                && this.cellWidth == that.cellWidth
                && this.attributes.equals(that.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(character, attributes, cellWidth);
    }

    @Override
    public String toString() {
        return "Cell{'" + character + "', width=" + cellWidth + ", " + attributes + "}";
    }
}