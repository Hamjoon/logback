package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class SpacePadder_spacePad_Test {

    /**
     * Helper that reproduces the logic of {@link SpacePadder#spacePad(StringBuilder, int)}
     * using the public {@code SPACES} array. This is used to generate the expected
     * padded string for assertions.
     */
    private static String buildExpected(int length) {
        if (length <= 0) {
            return "";
        }
        StringBuilder expected = new StringBuilder();
        // Append 32‑space blocks while possible
        while (length >= 32) {
            // 32 spaces
            expected.append(SpacePadder.SPACES[5]);
            length -= 32;
        }
        // Append the remaining bits (1,2,4,8,16)
        for (int i = 4; i >= 0; i--) {
            if ((length & (1 << i)) != 0) {
                expected.append(SpacePadder.SPACES[i]);
            }
        }
        return expected.toString();
    }

    /**
     * Provides the test data extracted from the JSON specification.
     *
     * <p>Each {@link Arguments} contains:
     * <ul>
     *   <li>initial content of the {@link StringBuilder} (may be {@code null})</li>
     *   <li>the {@code length} argument passed to {@code spacePad}</li>
     *   <li>the expected result – either a string of spaces or the sentinel
     *       {@code "NullPointerException"} indicating that an exception is expected</li>
     *   <li>a human‑readable description (used only for documentation purposes)</li>
     * </ul>
     */
    private static Stream<Arguments> spacePadProvider() {
        return Stream.of(// Zero length – empty builder stays empty
        Arguments.of("", 0, "", "Zero length should leave the StringBuilder unchanged (empty)."), // Single‑space cases
        Arguments.of("", 1, " ", "Length of 1 should append a single space."), Arguments.of("", 2, "  ", "Length of 2 should append two spaces (SPACES[1])."), Arguments.of("", 3, "   ", "Length of 3 (binary 11) should append 1 + 2 spaces = three spaces."), Arguments.of("", 4, "    ", "Length of 4 should append four spaces (SPACES[2])."), Arguments.of("", 5, "     ", "Length of 5 (binary 101) should append 4 + 1 spaces = five spaces."), Arguments.of("", 8, "        ", "Length of 8 should append eight spaces (SPACES[3])."), Arguments.of("", 16, "                ", "Length of 16 should append sixteen spaces (SPACES[4])."), Arguments.of("", 31, "                               ", "Length of 31 (bits 0‑4 set) should append 1+2+4+8+16 = 31 spaces."), Arguments.of("", 32, "                                ", "Length of exactly 32 should use SPACES[5] (32 spaces)."), Arguments.of("", 33, "                                 ", "Length 33 = 32 + 1 should append 32‑space block plus one extra space."), Arguments.of("", 64, "                                                                ", "Length 64 = two 32‑space blocks should result in 64 spaces."), Arguments.of("", 100, "                                                                                                    ", "Length 100 = 3×32 (96) + 4; should produce 100 spaces."), // Negative length – low five bits are honoured
        Arguments.of("", -1, "                               ", "Negative length -1 has lower five bits set, resulting in 31 spaces (1+2+4+8+16). Higher bits are ignored by the method."), // Existing content should be preserved
        Arguments.of("abc", 4, "abc    ", "When the StringBuilder already contains data, spaces are appended after the existing content."), // Null StringBuilder must raise NPE
        Arguments.of(null, 5, "NullPointerException", "Passing a null StringBuilder should throw NullPointerException"));
    }

    @Test
    void spacePad_zeroLength() {
        StringBuilder sb = new StringBuilder("initial");
        SpacePadder.spacePad(sb, 0);
        assertEquals("initial", sb.toString(), "When length is 0 the StringBuilder should remain unchanged");
    }

    @Test
    void spacePad_negativeLength() {
        StringBuilder sb = new StringBuilder("initial");
        SpacePadder.spacePad(sb, -5);
        assertEquals("initial", sb.toString(), "Negative length should be ignored and leave the StringBuilder unchanged");
    }

    @Test
    void spacePad_exactly32() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 32);
        // 32 spaces
        String expected = SpacePadder.SPACES[5];
        assertEquals(expected, sb.toString(), "Length 32 should produce exactly one 32‑space block");
    }

    @Test
    void spacePad_variousLengths() {
        int[] lengths = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 15, 16, 17, 31, 32, 33, 63, 64, 65, 100 };
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            String expected = buildExpected(len);
            assertEquals(expected, sb.toString(), "Incorrect padding for length " + len);
        }
    }

    @Test
    void spacePad_multiple32Blocks() {
        StringBuilder sb = new StringBuilder();
        // 3 * 32
        SpacePadder.spacePad(sb, 96);
        String expected = SpacePadder.SPACES[5] + SpacePadder.SPACES[5] + SpacePadder.SPACES[5];
        assertEquals(expected, sb.toString(), "Length 96 should produce three 32‑space blocks");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("spacePadProvider")
    void spacePad_parameterised(String initialContent, int length, String expectedResult, String description) {
        if ("NullPointerException".equals(expectedResult)) {
            // Expect a NPE when the StringBuilder argument is null
            assertThrows(NullPointerException.class, () -> SpacePadder.spacePad(null, length), description);
        } else {
            StringBuilder sb = (initialContent == null) ? null : new StringBuilder(initialContent);
            // Guard against accidental nulls in the test data (should not happen here)
            assertNotNull(sb, "StringBuilder must not be null for non‑exception cases");
            SpacePadder.spacePad(sb, length);
            assertEquals(expectedResult, sb.toString(), description);
        }
    }
}
