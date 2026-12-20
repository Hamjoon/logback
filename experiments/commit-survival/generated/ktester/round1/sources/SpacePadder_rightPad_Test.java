package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SpacePadder_rightPad_Test {

    private static Stream<Arguments> basicScenarios() {
        return Stream.of(// null string, desiredLength 0 → no padding
        Arguments.of("", null, 0, "", "When the input string is null and the desired length is zero, nothing should be appended and no padding should be added."), // null string, desiredLength 5 → five spaces
        Arguments.of("", null, 5, "     ", "When the input string is null and desired length is positive, the method should pad the buffer with exactly that many spaces."), // "abc", desiredLength 5 → "abc  "
        Arguments.of("", "abc", 5, "abc  ", "String length (3) is less than desired length (5); the method should append the string and then pad with two spaces."), // "abcdef", desiredLength 5 → no padding
        Arguments.of("", "abcdef", 5, "abcdef", "String length (6) exceeds desired length (5); the method should only append the string and add no padding."), // empty string, desiredLength 3 → three spaces
        Arguments.of("", "", 3, "   ", "Empty string with a positive desired length should result in a buffer containing only the required number of spaces."), // "test", desiredLength 4 → exact, no padding
        Arguments.of("", "test", 4, "test", "String length exactly matches desired length; no padding should be added."), // "test", desiredLength -2 → negative length, no padding
        Arguments.of("", "test", -2, "test", "Negative desired length is treated as no‑padding scenario; the method should simply append the string."), // pre-existing buffer "pre-", s="x", desiredLength 5 → "pre-x  "
        Arguments.of("pre-", "x", 5, "pre-x  ", "When the buffer already contains data, the method should append the string and then pad so that the total length of the newly added part equals the desired length."));
    }

    private static Stream<Arguments> edgeCases() {
        return Stream.of(Arguments.of("", "", 0, "", "Both buffer and string are empty and desired length is zero; result should remain empty."), Arguments.of("", "", -5, "", "Empty string with a negative desired length should produce no padding."), Arguments.of("", "hello", 0, "hello", "Non‑null string with desired length zero should be appended without any padding."), Arguments.of("pre-", null, 0, "pre-", "Existing buffer with null string and zero desired length should remain unchanged."), Arguments.of("pre-", null, 3, "pre-   ", "Null string causes only padding; buffer should receive exactly three spaces."));
    }

    private static Stream<Arguments> largePadding() {
        return Stream.of(Arguments.of("", null, 20, "                    ", "When no string is provided, the method should pad the buffer with twenty spaces."), Arguments.of("", "a", 20, "a                   ", "String of length 1 with desired length 20 results in one character followed by nineteen spaces."), Arguments.of("", "abc", 16, "abc             ", "String length 3, desired length 16 → thirteen spaces are appended."));
    }

    private static Stream<Arguments> existingBufferVariations() {
        return Stream.of(Arguments.of("pre-", "xyz", 2, "pre-xyz", "String longer than desired length; no padding is added, only the string is appended."), Arguments.of("pre-", "", 4, "pre-    ", "Empty string with positive desired length pads the existing buffer with exactly four spaces."), Arguments.of("pre-", "x", 0, "pre-x", "Desired length zero results in only the string being appended, no padding."), Arguments.of("pre-", "x", -3, "pre-x", "Negative desired length is treated as no‑padding; the string is simply appended."));
    }

    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(Arguments.of(null, null, 5, "NullPointerException", "Calling rightPad with a null StringBuilder should throw NullPointerException regardless of other parameters."), Arguments.of(null, "abc", 0, "NullPointerException", "Null buffer with a non‑null string should still result in NullPointerException before any processing."), Arguments.of(null, "xyz", -3, "NullPointerException", "Even when desiredLength is negative, the method attempts to append to a null buffer, causing NullPointerException."));
    }

    @Test
    @DisplayName("Smoke test – simple right padding")
    void smoke() {
        StringBuilder buf = new StringBuilder();
        String s = "a";
        SpacePadder.rightPad(buf, s, 4);
        assertEquals("a   ", buf.toString(), "String should be right‑padded with spaces");
    }

    @Test
    @DisplayName("Right pad with null string")
    void nullString() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, null, 3);
        assertEquals("   ", buf.toString(), "Null input should be treated as empty and padded");
    }

    @Test
    @DisplayName("Right pad when string length exceeds desired length")
    void longStringNoPadding() {
        StringBuilder buf = new StringBuilder();
        String s = "abcdef";
        SpacePadder.rightPad(buf, s, 4);
        assertEquals("abcdef", buf.toString(), "String longer than desired length must not be truncated");
    }

    @Test
    @DisplayName("Right pad with empty string")
    void emptyString() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "", 5);
        assertEquals("     ", buf.toString(), "Empty string should be padded to the requested length");
    }

    @Test
    @DisplayName("Right pad with zero desired length")
    void zeroDesiredLength() {
        StringBuilder buf = new StringBuilder();
        String s = "test";
        SpacePadder.rightPad(buf, s, 0);
        assertEquals("test", buf.toString(), "Zero desired length must leave the buffer unchanged");
    }

    @Test
    @DisplayName("Right pad with large desired length (uses SPACES array aggregation)")
    void lengthyPad() {
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        // 33 = 8 + 8 + 8 + 4 + 2 + 1 + 1 + 1 (covers all entries in SPACES)
        SpacePadder.rightPad(buf, s, 33);
        assertEquals("abc                               ", buf.toString(), "String should be right‑padded to 33 characters");
    }

    @Test
    @DisplayName("Right pad when desired length equals string length")
    void exactLength() {
        StringBuilder buf = new StringBuilder();
        String s = "hello";
        SpacePadder.rightPad(buf, s, 5);
        assertEquals("hello", buf.toString(), "No padding should be added when lengths match");
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[basic] {index}: {2}")
//     @MethodSource("basicScenarios")
//     void rightPadBasicScenarios(String initialBuf, String s, int desiredLength, String expected, String description) throws Exception {
//         StringBuilder buf = "null".equals(initialBuf) ? null : new StringBuilder(initialBuf);
//         Executable call = () -> SpacePadder.rightPad(buf, s, desiredLength);
//         if ("NullPointerException".equals(expected)) {
//             assertThrows(NullPointerException.class, call, description);
//         } else {
//             // No exception expected
//             call.execute();
//             assertEquals(expected, buf.toString(), description);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[edge] {index}: {2}")
//     @MethodSource("edgeCases")
//     void rightPadEdgeCases(String initialBuf, String s, int desiredLength, String expected, String description) throws Exception {
//         StringBuilder buf = "null".equals(initialBuf) ? null : new StringBuilder(initialBuf);
//         Executable call = () -> SpacePadder.rightPad(buf, s, desiredLength);
//         if ("NullPointerException".equals(expected)) {
//             assertThrows(NullPointerException.class, call, description);
//         } else {
//             call.execute();
//             assertEquals(expected, buf.toString(), description);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[large] {index}: {2}")
//     @MethodSource("largePadding")
//     void rightPadLargePadding(String initialBuf, String s, int desiredLength, String expected, String description) throws Exception {
//         StringBuilder buf = "null".equals(initialBuf) ? null : new StringBuilder(initialBuf);
//         Executable call = () -> SpacePadder.rightPad(buf, s, desiredLength);
//         call.execute();
//         assertEquals(expected, buf.toString(), description);
//     }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Unicode character handling")
    void rightPadUnicode() {
        StringBuilder buf = new StringBuilder();
        SpacePadder.rightPad(buf, "é", 3);
        assertEquals("é  ", buf.toString(), "Unicode character counts as a single character; two spaces are added to reach length 3.");
    }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[existing] {index}: {2}")
//     @MethodSource("existingBufferVariations")
//     void rightPadExistingBufferVariations(String initialBuf, String s, int desiredLength, String expected, String description) throws Exception {
//         StringBuilder buf = "null".equals(initialBuf) ? null : new StringBuilder(initialBuf);
//         Executable call = () -> SpacePadder.rightPad(buf, s, desiredLength);
//         call.execute();
//         assertEquals(expected, buf.toString(), description);
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[exception] {index}: {2}")
    @MethodSource("exceptionScenarios")
    void rightPadExceptionScenarios(String initialBuf, String s, int desiredLength, String expectedException, String description) {
        StringBuilder buf = "null".equals(initialBuf) ? null : new StringBuilder(initialBuf);
        Executable call = () -> SpacePadder.rightPad(buf, s, desiredLength);
        assertThrows(NullPointerException.class, call, description);
    }
}