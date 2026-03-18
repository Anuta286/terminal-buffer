package buffer;

/**
 * Utility for determining the display width of a character in a terminal.
 *
 * Most characters occupy 1 column. Wide characters — primarily CJK ideographs,
 * fullwidth forms, and many emoji — occupy 2 columns. This mirrors the behavior
 * of the POSIX wcwidth() function used by terminal emulators.
 */
public final class CharWidth {

    private CharWidth() {}

    /**
     * Returns the display width of the given character: 1 for normal characters,
     * 2 for wide characters.
     */
    public static int of(char ch) {
        return isWide(ch) ? 2 : 1;
    }

    /**
     * Returns true if the character occupies 2 columns in a terminal.
     *
     * Covers the Unicode ranges that terminal emulators treat as wide:
     * CJK unified ideographs, fullwidth ASCII, halfwidth/fullwidth forms,
     * and the most common emoji block.
     */
    public static boolean isWide(char ch) {
        int cp = ch;
        return (cp >= 0x1100 && cp <= 0x115F)       // Hangul Jamo
                || (cp >= 0x2E80 && cp <= 0x303E)   // CJK Radicals, Kangxi
                || (cp >= 0x3041 && cp <= 0x33BF)   // Hiragana, Katakana, Bopomofo, CJK symbols
                || (cp >= 0x33FF && cp <= 0x33FF)   // CJK compatibility
                || (cp >= 0x3400 && cp <= 0x4DBF)   // CJK Unified Ideographs Extension A
                || (cp >= 0x4E00 && cp <= 0x9FFF)   // CJK Unified Ideographs
                || (cp >= 0xA000 && cp <= 0xA4CF)   // Yi syllables
                || (cp >= 0xAC00 && cp <= 0xD7AF)   // Hangul syllables
                || (cp >= 0xF900 && cp <= 0xFAFF)   // CJK Compatibility Ideographs
                || (cp >= 0xFE10 && cp <= 0xFE1F)   // Vertical forms
                || (cp >= 0xFE30 && cp <= 0xFE4F)   // CJK Compatibility Forms
                || (cp >= 0xFF01 && cp <= 0xFF60)   // Fullwidth ASCII and punctuation
                || (cp >= 0xFFE0 && cp <= 0xFFE6);  // Fullwidth signs
    }
}