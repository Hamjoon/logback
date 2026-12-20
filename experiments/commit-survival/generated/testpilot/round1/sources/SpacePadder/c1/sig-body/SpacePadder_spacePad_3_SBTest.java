package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SBTest {

    @Test
    public void testSpacePad() {
        int[] lengths = {
                0, 1, 2, 3, 4, 5, 6, 7, 8,
                15, 16, 31, 32, 33, 63, 64, 100
        };

        for (int len : lengths) {
            StringBuilder sb = new StringBuilder("prefix");
            SpacePadder.spacePad(sb, len);
            String expected = "prefix" + repeat(' ', len);
            assertEquals("Incorrect padding for length " + len, expected, sb.toString());
        }
    }

    private static String repeat(char c, int count) {
        if (count <= 0) {
            return "";
        }
        char[] chars = new char[count];
        java.util.Arrays.fill(chars, c);
        return new String(chars);
    }
}
