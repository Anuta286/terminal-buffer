package buffer;

/**
 * A utility class for test purposes.
 */
public final class TestUtils {

    public static String repeatString(String str, int count) {
        if (count <= 0) return "";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) {
            result.append(str);
        }
        return result.toString();
    }

}
