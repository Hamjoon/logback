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
class SpacePadder_rightPad_Test {

    /**
     * Provides the matrix of inputs taken from the JSON description.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>initial content of the buffer (always an empty string in the supplied data)</li>
     *   <li>the string {@code s} to be padded (may be {@code null} or empty)</li>
     *   <li>the desired total length after padding</li>
     *   <li>the expected buffer content after invoking {@code rightPad}</li>
     *   <li>a short description useful for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> provideRightPadScenarios() {
        return Stream.of(// s is null
        Arguments.of("", null, 3, "   ", "null s, positive length → only spaces"), Arguments.of("", null, 0, "", "null s, zero length → empty buffer"), Arguments.of("", null, -2, "", "null s, negative length → no padding"), // s non‑null, shorter than desiredLength
        Arguments.of("", "abc", 6, "abc   ", "shorter s, padding added"), // s length equals desiredLength
        Arguments.of("", "abcd", 4, "abcd", "s length equals desiredLength → no padding"), // s longer than desiredLength
        Arguments.of("", "longer", 4, "longer", "s longer than desiredLength → no truncation"), // empty string as s
        Arguments.of("", "", 4, "    ", "empty s, positive length → only spaces"), Arguments.of("", "", 0, "", "empty s, zero length → empty buffer"));
    }

    @Test
    void rightPad_basicPadding() {
        StringBuilder buf = new StringBuilder();
        String s = "a";
        SpacePadder.rightPad(buf, s, 4);
        assertEquals("a   ", buf.toString(), "String should be right‑padded with spaces to length 4");
    }

    @Test
    void rightPad_nullString() {
        StringBuilder buf = new StringBuilder();
        String s = null;
        SpacePadder.rightPad(buf, s, 2);
        assertEquals("  ", buf.toString(), "Null input should be treated as empty and padded to the desired length");
    }

    @Test
    void rightPad_longStringNoPadding() {
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        SpacePadder.rightPad(buf, s, 2);
        assertEquals("abc", buf.toString(), "When the string is longer than the desired length, it should be left unchanged");
    }

    @Test
    void rightPad_lengthyPad() {
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        // 30 spaces needed after "abc"
        int desiredLength = 33;
        SpacePadder.rightPad(buf, s, desiredLength);
        String expected = "abc" + " ".repeat(desiredLength - s.length());
        assertEquals(expected, buf.toString(), "String should be right‑padded with the correct number of spaces for a large desired length");
    }

    @Test
    void rightPad_zeroDesiredLength() {
        StringBuilder buf = new StringBuilder();
        String s = "a";
        SpacePadder.rightPad(buf, s, 0);
        assertEquals("a", buf.toString(), "When desired length is zero, the original string should be returned unchanged");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideRightPadScenarios")
    void rightPad_parameterised(String initialBuf, String s, int desiredLength, String expected, String description) {
        // The test data never uses a null buffer, so we can safely create it.
        StringBuilder buf = new StringBuilder(initialBuf);
        SpacePadder.rightPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString(), description);
    }

    @Test
    void rightPad_nullBuffer_nonNullString() {
        StringBuilder buf = null;
        String s = "abc";
        int desiredLength = 5;
        assertThrows(NullPointerException.class, () -> SpacePadder.rightPad(buf, s, desiredLength), "When buf is null and s is non‑null, a NullPointerException must be thrown");
    }

    @Test
    void rightPad_nullBuffer_nullString() {
        StringBuilder buf = null;
        String s = null;
        int desiredLength = 4;
        assertThrows(NullPointerException.class, () -> SpacePadder.rightPad(buf, s, desiredLength), "When both buf and s are null, a NullPointerException must be thrown");
    }
}
