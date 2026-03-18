package buffer;

import java.util.Arrays;

/**
 * A fixed-width horizontal row of cells in the terminal grid.
 *
 * Line is mutable — the buffer owns its lines and modifies them in place.
 * This is intentional: creating a new Line object for every keystroke would
 * generate enormous garbage in a hot path.
 *
 * Scrollback lines are never modified after being pushed off the screen,
 * so mutability is safe as long as the buffer enforces that rule.
 */
public final class Line {

    private final Cell[] cells;

    public Line(int width) {
        if (width <= 0) throw new IllegalArgumentException("Width must be > 0, got: " + width);
        this.cells = new Cell[width];
        Arrays.fill(cells, Cell.EMPTY);
    }

    /** Copy constructor — used when pushing a screen line into scrollback. */
    public Line(Line other) {
        this.cells = Arrays.copyOf(other.cells, other.cells.length);
    }

    public int getWidth() { return cells.length; }

    public Cell getCell(int col) {
        checkCol(col);
        return cells[col];
    }

    public void setCell(int col, Cell cell) {
        checkCol(col);
        cells[col] = cell;
    }

    public void fill(char ch, CellAttributes attrs) {
        Cell filled = new Cell(ch, attrs);
        Arrays.fill(cells, filled);
    }

    public void clear() {
        Arrays.fill(cells, Cell.EMPTY);
    }

    /**
     * Inserts a cell at the given column, shifting everything from that column
     * rightward by one. The rightmost cell is discarded (it falls off the edge).
     * Returns the cell that was pushed off the end (the caller may need it for
     * wrapping to the next line).
     */
    public Cell insertCellAt(int col, Cell cell) {
        checkCol(col);
        Cell pushed = cells[cells.length - 1];          // save the cell falling off
        System.arraycopy(cells, col, cells, col + 1, cells.length - col - 1);
        cells[col] = cell;
        return pushed;
    }

    /**
     * Returns the line content as a plain string, trimming trailing spaces.
     * Useful for tests and debugging.
     */
    public String getText() {
        StringBuilder sb = new StringBuilder(cells.length);
        for (Cell cell : cells) {
            sb.append(cell.getCharacter());
        }
        // Trim trailing spaces so output is readable
        int end = sb.length();
        while (end > 0 && sb.charAt(end - 1) == ' ') end--;
        return sb.substring(0, end);
    }

    /**
     * Returns the full line content as a string including trailing spaces,
     * always exactly `width` characters long.
     */
    public String getTextPadded() {
        StringBuilder sb = new StringBuilder(cells.length);
        for (Cell cell : cells) {
            sb.append(cell.getCharacter());
        }
        return sb.toString();
    }

    private void checkCol(int col) {
        if (col < 0 || col >= cells.length) {
            throw new IndexOutOfBoundsException(
                    "Column " + col + " out of bounds for line width " + cells.length);
        }
    }

    @Override
    public String toString() {
        return "Line{\"" + getText() + "\"}";
    }
}