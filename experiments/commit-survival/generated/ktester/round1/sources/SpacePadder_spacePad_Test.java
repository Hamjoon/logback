package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SpacePadder_spacePad_Test {

    /**
     * Helper that builds a string consisting of {@code count} space characters.
     */
    private static String spaces(int count) {
        return " ".repeat(Math.max(0, count));
    }

    /**
     * Provides a stream of arguments representing the JSON test cases.
     * Each argument consists of:
     *   - initial content for the StringBuilder (may be null)
     *   - padding length
     *   - expected result (String) or the special marker {@code "NPE"} to indicate
     *     that a {@link NullPointerException} is expected.
     */
    private static Stream<Arguments> spacePadProvider() {
        return Stream.of(// length 0
        Arguments.of("", 0, ""), // simple positive lengths
        Arguments.of("", 1, " "), Arguments.of("", 2, "  "), Arguments.of("", 3, "   "), Arguments.of("", 4, "    "), Arguments.of("", 5, "     "), Arguments.of("", 7, "       "), Arguments.of("", 8, "        "), Arguments.of("", 15, "               "), Arguments.of("", 16, "                "), Arguments.of("", 31, "                               "), Arguments.of("", 32, "                                "), Arguments.of("", 33, "                                 "), Arguments.of("", 63, "                                                               "), Arguments.of("", 64, "                                                                "), Arguments.of("", 96, "                                                                            "), Arguments.of("", 100, "                                                                                    "), // negative lengths – note the bit‑wise behaviour
        // 31 spaces
        Arguments.of("", -1, "                               "), // no low‑bits set
        Arguments.of("", -32, ""), // existing content should be preserved
        Arguments.of("abc", 5, "abc     "), // null StringBuilder – expect NPE
        Arguments.of(null, 0, "NPE"));
    }

    @Test
    void padsExactPowersOfTwo() {
        // 1, 2, 4, 8, 16, 32 spaces
        int[] lengths = { 1, 2, 4, 8, 16, 32 };
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(spaces(len), sb.toString(), "Failed to pad exactly " + len + " spaces");
        }
    }

    @Test
    void padsCombinationOfBlocks() {
        // Lengths that are not a single power of two but are less than 32.
        // The binary representation determines which pre‑computed blocks are used.
        int[] lengths = { 3, 5, 6, 7, 9, 10, 12, 15, 17, 23, 31 };
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(spaces(len), sb.toString(), "Failed to pad " + len + " spaces (combination case)");
        }
    }

    @Test
    void padsLengthGreaterThanThirtyTwo() {
        // Lengths that require one or more full 32‑space blocks plus a remainder.
        int[] lengths = { 33, 40, 48, 63, 64, 70, 96, 100 };
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(spaces(len), sb.toString(), "Failed to pad " + len + " spaces (greater than 32 case)");
        }
    }

    @Test
    void padsZeroLength() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 0);
        assertEquals("", sb.toString(), "Padding with length 0 should produce an empty string");
    }

    @Test
    void padsNegativeLengthIsNoOp() {
        // The implementation does not guard against negative values,
        // but the while‑loop and bit‑checks simply do nothing for -32.
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, -32);
        assertEquals("", sb.toString(), "Negative length -32 should result in no padding");
    }

    @ParameterizedTest(name = "spacePad(''{0}'', {1}) → ''{2}''")
    @MethodSource("spacePadProvider")
    void testSpacePadParameterized(String initialContent, int length, String expected) {
        if ("NPE".equals(expected)) {
            // Expect a NullPointerException when the StringBuilder argument is null
            assertThrows(NullPointerException.class, () -> SpacePadder.spacePad(null, length), "Expected NullPointerException for null StringBuilder");
            return;
        }
        StringBuilder sb = (initialContent == null) ? null : new StringBuilder(initialContent);
        // Guard against accidental null – the test data above only uses null for the NPE case
        assertNotNull(sb, "StringBuilder should not be null for normal cases");
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), () -> "Incorrect padding for length " + length + " with initial content '" + initialContent + "'");
    }

    @Test
    void padsNullStringBuilderThrowsNPE() {
        assertThrows(NullPointerException.class, () -> SpacePadder.spacePad(null, 0), "Passing a null StringBuilder should throw NullPointerException.");
    }
}
