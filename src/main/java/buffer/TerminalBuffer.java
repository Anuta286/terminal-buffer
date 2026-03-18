package buffer;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * The core data structure of a terminal emulator.
 *
 * The buffer is a grid of {@link Cell} objects organized into two regions:
 *
 * <ul>
 *   <li><b>Screen</b> — a {@code width × height} grid of cells. This is
 *       the visible area. All editing operations target this region.</li>
 *   <li><b>Scrollback</b> — lines pushed off the top of the screen when new
 *       content arrives at the bottom. Lines in scrollback are immutable once
 *       added and capped at {@code maxScrollback} entries.</li>
 * </ul>
 *
 * <h2>Cursor</h2>
 * A cursor position ({@code cursorCol}, {@code cursorRow}) determines where the
 * next character will be written. Cursor movement is always clamped to screen
 * bounds — it never throws.
 *
 * <h2>Attributes</h2>
 * A {@link CellAttributes} instance (the "current pen") is applied to every
 * character written via {@link #write} or {@link #insert}, and to every cell
 * filled via {@link #fillLine}. Change it with {@link #setAttributes} before
 * writing.
 *
 * <h2>Logical row indexing</h2>
 * Content access methods ({@link #getChar}, {@link #getAttrsAt},
 * {@link #getLineText}) use a <em>logical row index</em> that spans both
 * regions:
 * <pre>
 *   0 .. scrollbackSize-1          → scrollback lines (oldest first)
 *   scrollbackSize .. total-1      → screen lines (top to bottom)
 * </pre>
 */
public class TerminalBuffer {

    private int width;
    private int height;
    private final int maxScrollback;
    private Line[] screen;
    private final Deque<Line> scrollback;  // front = oldest, back = newest

    private int cursorCol = 0;
    private int cursorRow = 0;
    private CellAttributes currentAttributes = CellAttributes.DEFAULT;

    /**
     * Creates a new buffer with all cells blank and the cursor at (0, 0).
     *
     * @param width         number of columns; must be &gt; 0
     * @param height        number of rows;    must be &gt; 0
     * @param maxScrollback maximum number of scrollback lines to retain; 0 disables scrollback
     * @throws IllegalArgumentException if width or height are non-positive, or maxScrollback is negative
     */
    public TerminalBuffer(int width, int height, int maxScrollback) {
        if (width <= 0) throw new IllegalArgumentException("width must be > 0");
        if (height <= 0) throw new IllegalArgumentException("height must be > 0");
        if (maxScrollback < 0) throw new IllegalArgumentException("maxScrollback must be >= 0");

        this.width = width;
        this.height = height;
        this.maxScrollback = maxScrollback;
        this.screen = new Line[height];
        this.scrollback = new ArrayDeque<>();

        for (int i = 0; i < height; i++) {
            screen[i] = new Line(width);
        }
    }

    public int getWidth()          { return width; }
    public int getHeight()         { return height; }
    public int getMaxScrollback()  { return maxScrollback; }
    public int getScrollbackSize() { return scrollback.size(); }

    public int getCursorCol() { return cursorCol; }
    public int getCursorRow() { return cursorRow; }

    /** Moves the cursor to {@code (col, row)}, clamping to screen bounds. */
    public void setCursor(int col, int row) {
        this.cursorCol = clampCol(col);
        this.cursorRow = clampRow(row);
    }

    /** Moves the cursor up by {@code n} rows, stopping at row 0. */
    public void moveCursorUp(int n)    { cursorRow = clampRow(cursorRow - n); }

    /** Moves the cursor down by {@code n} rows, stopping at the last row. */
    public void moveCursorDown(int n)  { cursorRow = clampRow(cursorRow + n); }

    /** Moves the cursor left by {@code n} columns, stopping at column 0. */
    public void moveCursorLeft(int n)  { cursorCol = clampCol(cursorCol - n); }

    /** Moves the cursor right by {@code n} columns, stopping at the last column. */
    public void moveCursorRight(int n) { cursorCol = clampCol(cursorCol + n); }

    /** Sets the attributes applied to all subsequent write and fill operations. */
    public void setAttributes(CellAttributes attributes) {
        this.currentAttributes = attributes;
    }

    public CellAttributes getAttributes() {
        return currentAttributes;
    }

    /**
     * Writes {@code text} at the cursor position in overwrite mode.
     * Wide characters occupy 2 columns — if a wide character would start at the
     * last column, the cursor wraps first. The column after a wide character is
     * set to {@link Cell#WIDE_PLACEHOLDER}.
     */
    public void write(String text) {
        if (text == null || text.isEmpty()) return;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            int charWidth = CharWidth.of(ch);

            if (charWidth == 2 && cursorCol == width - 1) {
                screen[cursorRow].setCell(cursorCol, Cell.EMPTY);
                advanceCursor(1);
            }

            screen[cursorRow].setCell(cursorCol, new Cell(ch, currentAttributes, charWidth));
            if (charWidth == 2 && cursorCol + 1 < width) {
                screen[cursorRow].setCell(cursorCol + 1, Cell.WIDE_PLACEHOLDER);
            }
            advanceCursor(charWidth);
        }
    }

    /**
     * Inserts {@code text} at the cursor position, shifting existing characters right.
     * Wide characters are handled the same way as in {@link #write}.
     */
    public void insert(String text) {
        if (text == null || text.isEmpty()) return;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            int charWidth = CharWidth.of(ch);
            int insertRow = cursorRow;

            if (charWidth == 2 && cursorCol == width - 1) {
                advanceCursor(1);
            }

            Cell pushed = screen[cursorRow].insertCellAt(cursorCol, new Cell(ch, currentAttributes, charWidth));
            if (charWidth == 2 && cursorCol + 1 < width) {
                screen[cursorRow].setCell(cursorCol + 1, Cell.WIDE_PLACEHOLDER);
            }
            advanceCursor(charWidth);

            if (!pushed.isEmpty()) {
                int cascadeRow = insertRow + 1;
                while (!pushed.isEmpty()) {
                    if (cascadeRow >= height) {
                        scrollUp();
                        cascadeRow = height - 1;
                    }
                    pushed = screen[cascadeRow].insertCellAt(0, pushed);
                    cascadeRow++;
                }
            }
        }
    }

    private void advanceCursor(int steps) {
        cursorCol += steps;
        if (cursorCol >= width) {
            cursorCol = 0;
            if (cursorRow < height - 1) {
                cursorRow++;
            } else {
                scrollUp();
            }
        }
    }

    /**
     * Fills every cell on the cursor's current row with {@code ch}
     * using the current attributes. Does not move the cursor.
     */
    public void fillLine(char ch) {
        screen[cursorRow].fill(ch, currentAttributes);
    }

    /**
     * Inserts a blank line at the bottom of the screen by scrolling up.
     * The top screen line moves into scrollback.
     */
    public void insertEmptyLine() {
        scrollUp();
    }

    /** Blanks all cells on the screen. Scrollback is not affected. */
    public void clearScreen() {
        for (Line line : screen) {
            line.clear();
        }
    }

    /** Blanks all cells on the screen and removes all scrollback lines. */
    public void clearScreenAndScrollback() {
        clearScreen();
        scrollback.clear();
    }

    /**
     * Returns the character at {@code (col, logicalRow)}.
     *
     * @param col        column index (0-based)
     * @param logicalRow logical row index spanning scrollback and screen
     */
    public char getChar(int col, int logicalRow) {
        return getLine(logicalRow).getCell(col).getCharacter();
    }

    /**
     * Returns the {@link CellAttributes} at {@code (col, logicalRow)}.
     *
     * @param col        column index (0-based)
     * @param logicalRow logical row index spanning scrollback and screen
     */
    public CellAttributes getAttrsAt(int col, int logicalRow) {
        return getLine(logicalRow).getCell(col).getAttributes();
    }

    /**
     * Returns the trimmed text content of the line at {@code logicalRow}.
     *
     * @param logicalRow logical row index spanning scrollback and screen
     */
    public String getLineText(int logicalRow) {
        return getLine(logicalRow).getText();
    }

    /** Returns all screen rows joined by {@code '\n'}, with trailing spaces trimmed per row. */
    public String getScreenText() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < height; r++) {
            if (r > 0) sb.append('\n');
            sb.append(screen[r].getText());
        }
        return sb.toString();
    }

    /**
     * Returns all scrollback lines followed by all screen rows, joined by {@code '\n'},
     * with trailing spaces trimmed per row. Scrollback lines appear first (oldest first).
     */
    public String getAllText() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Line line : scrollback) {
            if (!first) sb.append('\n');
            sb.append(line.getText());
            first = false;
        }
        for (int r = 0; r < height; r++) {
            if (!first) sb.append('\n');
            sb.append(screen[r].getText());
            first = false;
        }
        return sb.toString();
    }

    protected int clampCol(int col) { return Math.max(0, Math.min(col, width - 1)); }
    protected int clampRow(int row) { return Math.max(0, Math.min(row, height - 1)); }

    /**
     * Resizes the screen to {@code newWidth × newHeight}.
     *
     * Strategy: truncate and pad.
     * - Lines wider than {@code newWidth} are truncated on the right.
     * - Lines narrower than {@code newWidth} are padded with empty cells.
     * - If {@code newHeight > height}, blank rows are added at the bottom.
     * - If {@code newHeight < height}, rows are removed from the bottom.
     *   Content is not re-flowed.
     *
     * The cursor is clamped to the new bounds after resize.
     */
    public void resize(int newWidth, int newHeight) {
        if (newWidth <= 0) throw new IllegalArgumentException("newWidth must be > 0");
        if (newHeight <= 0) throw new IllegalArgumentException("newHeight must be > 0");

        Line[] newScreen = new Line[newHeight];
        int rowsToCopy = Math.min(height, newHeight);

        for (int r = 0; r < rowsToCopy; r++) {
            newScreen[r] = resizeLine(screen[r], newWidth);
        }
        for (int r = rowsToCopy; r < newHeight; r++) {
            newScreen[r] = new Line(newWidth);
        }

        this.screen = newScreen;
        this.width  = newWidth;
        this.height = newHeight;

        cursorCol = clampCol(cursorCol);
        cursorRow = clampRow(cursorRow);
    }

    private Line resizeLine(Line line, int newWidth) {
        Line resized = new Line(newWidth);
        int colsToCopy = Math.min(line.getWidth(), newWidth);
        for (int c = 0; c < colsToCopy; c++) {
            resized.setCell(c, line.getCell(c));
        }
        return resized;
    }

    protected Line getScreenLine(int row) {
        if (row < 0 || row >= height) {
            throw new IndexOutOfBoundsException("Row " + row + " out of screen bounds");
        }
        return screen[row];
    }

    protected Line getLine(int logicalRow) {
        int scrollbackSize = scrollback.size();
        if (logicalRow < scrollbackSize) {
            int i = 0;
            for (Line line : scrollback) {
                if (i == logicalRow) return line;
                i++;
            }
            throw new IndexOutOfBoundsException("logicalRow: " + logicalRow);
        } else {
            return screen[logicalRow - scrollbackSize];
        }
    }

    /**
     * Pushes the top screen line into scrollback, shifts all screen rows up by one,
     * and places a fresh blank line at the bottom. This is the only way scrollback grows.
     * If scrollback is at capacity, the oldest entry is evicted first.
     */
    protected void scrollUp() {
        Line departing = new Line(screen[0]);
        if (scrollback.size() == maxScrollback && maxScrollback > 0) {
            scrollback.pollFirst();
        }
        if (maxScrollback > 0) {
            scrollback.addLast(departing);
        }
        System.arraycopy(screen, 1, screen, 0, height - 1);
        screen[height - 1] = new Line(width);
    }
}