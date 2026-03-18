package buffer;

import java.util.ArrayDeque;
import java.util.Deque;

public class TerminalBuffer {

    private final int width;
    private final int height;
    private final int maxScrollback;
    private final Line[] screen;
    private final Deque<Line> scrollback;  // front = oldest, back = newest

    private int cursorCol = 0;
    private int cursorRow = 0;
    private CellAttributes currentAttributes = CellAttributes.DEFAULT;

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

    public void setCursor(int col, int row) {
        this.cursorCol = clampCol(col);
        this.cursorRow = clampRow(row);
    }

    public void moveCursorUp(int n)    { cursorRow = clampRow(cursorRow - n); }
    public void moveCursorDown(int n)  { cursorRow = clampRow(cursorRow + n); }
    public void moveCursorLeft(int n)  { cursorCol = clampCol(cursorCol - n); }
    public void moveCursorRight(int n) { cursorCol = clampCol(cursorCol + n); }

    public void setAttributes(CellAttributes attributes) {
        this.currentAttributes = attributes;
    }

    public CellAttributes getAttributes() {
        return currentAttributes;
    }

    public void write(String text) {
        if (text == null || text.isEmpty()) return;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            screen[cursorRow].setCell(cursorCol, new Cell(ch, currentAttributes));

            if (cursorCol < width - 1) {
                cursorCol++;
            } else {
                cursorCol = 0;
                if (cursorRow < height - 1) {
                    cursorRow++;
                } else {
                    scrollUp();
                }
            }
        }
    }

    public void insert(String text) {
        if (text == null || text.isEmpty()) return;

        for (int i = 0; i < text.length(); i++) {
            Cell newCell = new Cell(text.charAt(i), currentAttributes);
            int insertRow = cursorRow;

            Cell pushed = screen[cursorRow].insertCellAt(cursorCol, newCell);

            if (cursorCol < width - 1) {
                cursorCol++;
            } else {
                cursorCol = 0;
                if (cursorRow < height - 1) {
                    cursorRow++;
                } else {
                    scrollUp();
                }
            }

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

    public void fillLine(char ch) {
        screen[cursorRow].fill(ch, currentAttributes);
    }

    public void insertEmptyLine() {
        scrollUp();
    }

    public void clearScreen() {
        for (Line line : screen) {
            line.clear();
        }
    }

    public void clearScreenAndScrollback() {
        clearScreen();
        scrollback.clear();
    }

    public char getChar(int col, int logicalRow) {
        return getLine(logicalRow).getCell(col).getCharacter();
    }

    public CellAttributes getAttrsAt(int col, int logicalRow) {
        return getLine(logicalRow).getCell(col).getAttributes();
    }

    public String getLineText(int logicalRow) {
        return getLine(logicalRow).getText();
    }

    public String getScreenText() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < height; r++) {
            if (r > 0) sb.append('\n');
            sb.append(screen[r].getText());
        }
        return sb.toString();
    }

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