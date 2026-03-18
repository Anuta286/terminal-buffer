package buffer;

import java.util.ArrayDeque;
import java.util.Deque;

public class TerminalBuffer {

    private final int width;
    private final int height;
    private final int maxScrollback;
    private final Line[] screen;
    private final Deque<Line> scrollback;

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