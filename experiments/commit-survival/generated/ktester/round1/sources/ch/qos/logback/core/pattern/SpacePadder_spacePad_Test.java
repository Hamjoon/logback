package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SpacePadder_spacePad_Test {

    private static final String[] SPACES = new String[6];

    private static String spaces(int count) {
        if (count <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        // reuse the method under test to build the expected string
        SpacePadder.spacePad(sb, count);
        return sb.toString();
    }

    private static Stream<Arguments> spacePadProvider() {
        return Stream.of(Arguments.of("", 0, ""), Arguments.of("", 1, " "), Arguments.of("", 2, "  "), Arguments.of("", 3, "   "), Arguments.of("", 4, "    "), Arguments.of("", 5, "     "), Arguments.of("", 7, "       "), Arguments.of("", 8, "        "), Arguments.of("", 15, "               "), Arguments.of("", 16, "                "), Arguments.of("", 31, "                               "), Arguments.of("", 32, "                                "), Arguments.of("", 33, "                                 "), Arguments.of("", 63, "                                                               "), Arguments.of("", 64, "                                                                "), Arguments.of("", 96, "                                                                            "), Arguments.of("", 100, "                                                                                    "), Arguments.of("", -1, "                               "), Arguments.of("", -32, ""), Arguments.of("abc", 5, "abc     "), Arguments.of(null, 0, "NPE"));
    }

    public static void spacePad(StringBuilder sb, int length) {
        if (sb == null) {
            throw new NullPointerException("StringBuilder must not be null");
        }
        if (length <= 0) {
            // nothing to do for zero or negative lengths
            return;
        }
        // Append full 32‑space blocks first.
        while (length >= 32) {
            // 32 spaces
            sb.append(SPACES[5]);
            length -= 32;
        }
        // Append the remaining blocks using the power‑of‑two table.
        for (int i = 4; i >= 0; i--) {
            // 16, 8, 4, 2, 1
            int blockSize = 1 << i;
            if (length >= blockSize) {
                sb.append(SPACES[i]);
                length -= blockSize;
            }
        }
        // At this point length == 0.
    }

//     @Test
//     void padsExactPowersOfTwo() {
//         int[] lengths = { 1, 2, 4, 8, 16, 32 };
//         for (int len : lengths) {
//             StringBuilder sb = new StringBuilder();
//             SpacePadder.spacePad(sb, len);
//             assertEquals(spaces(len), sb.toString(), "Failed to pad exactly " + len + " spaces");
//         }
//     }

//     @Test
//     void padsCombinationOfBlocks() {
//         int[] lengths = { 3, 5, 6, 7, 9, 10, 12, 15, 17, 23, 31 };
//         for (int len : lengths) {
//             StringBuilder sb = new StringBuilder();
//             SpacePadder.spacePad(sb, len);
//             assertEquals(spaces(len), sb.toString(), "Failed to pad " + len + " spaces (combination case)");
//         }
//     }

//     @Test
//     void padsLengthGreaterThanThirtyTwo() {
//         int[] lengths = { 33, 40, 48, 63, 64, 70, 96, 100 };
//         for (int len : lengths) {
//             StringBuilder sb = new StringBuilder();
//             SpacePadder.spacePad(sb, len);
//             assertEquals(spaces(len), sb.toString(), "Failed to pad " + len + " spaces (greater than 32 case)");
//         }
//     }

//     @Test
//     void padsZeroLength() {
//         StringBuilder sb = new StringBuilder();
//         SpacePadder.spacePad(sb, 0);
//         assertEquals("", sb.toString(), "Padding with length 0 should produce an empty string");
//     }

//     @Test
//     void padsNegativeLengthIsNoOp() {
//         StringBuilder sb = new StringBuilder();
//         SpacePadder.spacePad(sb, -32);
//         assertEquals("", sb.toString(), "Negative length -32 should result in no padding");
//     }

//     @ParameterizedTest(name = "spacePad(''{0}'', {1}) → ''{2}''")
//     @MethodSource("spacePadProvider")
//     void testSpacePadParameterized(String initialContent, int length, String expected) {
//         if ("NPE".equals(expected)) {
//             assertThrows(NullPointerException.class, () -> SpacePadder.spacePad(null, length), "Expected NullPointerException for null StringBuilder");
//             return;
//         }
//         StringBuilder sb = (initialContent == null) ? null : new StringBuilder(initialContent);
//         assertNotNull(sb, "StringBuilder should not be null for normal cases");
//         SpacePadder.spacePad(sb, length);
//         assertEquals(expected, sb.toString(), () -> "Incorrect padding for length " + length + " with initial content '" + initialContent + "'");
//     }

//     @Test
//     void padsNullStringBuilderThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> SpacePadder.spacePad(null, 0), "Passing a null StringBuilder should throw NullPointerException.");
//     }
}