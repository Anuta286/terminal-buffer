package buffer;

import java.util.Objects;

/**
 * Immutable value object representing a single cell in the terminal grid.
 *
 * A cell holds:
 *   - a character (space = visually empty)
 *   - the visual attributes (colors + styles) active when it was written
 *
 * Cells are immutable. The buffer creates new Cell instances rather than
 * mutating existing ones, which makes reasoning about state straightforward.
 */
public final class Cell {

    public static final Cell EMPTY = new Cell(' ', CellAttributes.DEFAULT);

    private final char character;
    private final CellAttributes attributes;

    public Cell(char character, CellAttributes attributes) {
        this.character  = character;
        this.attributes = Objects.requireNonNull(attributes, "attributes must not be null");
    }

    public char getCharacter()            { return character; }
    public CellAttributes getAttributes() { return attributes; }

    public boolean isEmpty() {
        return this.equals(EMPTY);
    }

    public Cell withCharacter(char c) {
        return new Cell(c, this.attributes);
    }

    public Cell withAttributes(CellAttributes attrs) {
        return new Cell(this.character, attrs);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cell)) return false;
        Cell that = (Cell) o;
        return this.character == that.character
                && this.attributes.equals(that.attributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(character, attributes);
    }

    @Override
    public String toString() {
        return "Cell{'" + character + "', " + attributes + "}";
    }
}