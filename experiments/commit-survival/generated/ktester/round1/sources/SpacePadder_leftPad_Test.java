package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SpacePadder_leftPad_Test {

    static Stream<Arguments> nullStringHandlingProvider() {
        return Stream.of(// positive desired length
        Arguments.of("", null, 5, "     "), // zero desired length
        Arguments.of("", null, 0, ""), // negative desired length
        Arguments.of("", null, -3, ""));
    }

    static Stream<Arguments> nonNullShorterProvider() {
        return Stream.of(// 3 spaces + "abc"
        Arguments.of("", "abc", 6, "   abc"), // 4 spaces, empty string
        Arguments.of("", "", 4, "    "));
    }

    static Stream<Arguments> nonNullEqualOrLongerProvider() {
        return Stream.of(Arguments.of("", "hello", 5, "hello"), Arguments.of("", "longerString", 5, "longerString"), Arguments.of("prefix", "xyz", 2, "prefixxyz"));
    }

    static Stream<Arguments> zeroDesiredLengthProvider() {
        return Stream.of(Arguments.of("", "abc", 0, "abc"), Arguments.of("prefix", "def", 0, "prefixdef"));
    }

    static Stream<Arguments> negativeDesiredLengthProvider() {
        return Stream.of(Arguments.of("", "xyz", -5, "xyz"), Arguments.of("pre", "data", -1, "predata"));
    }

    static Stream<Arguments> largePaddingProvider() {
        return Stream.of(// 20 desired -> 19 spaces + "a"
        Arguments.of("", "a", 20, "                   a"), // null string, 25 spaces expected
        Arguments.of("", null, 25, "                         "));
    }

    static Stream<Arguments> bufferPrefilledNullStringProvider() {
        return Stream.of(Arguments.of("init", null, 5, "init     "), Arguments.of("init", null, -3, "init"));
    }

    static Stream<Arguments> bufferPrefilledNonNullProvider() {
        return Stream.of(Arguments.of("pre", "xy", 6, "pre    xy"), Arguments.of("pre", "longer", 5, "prelonger"));
    }

    static Stream<Arguments> emptyStringWithBufferProvider() {
        return Stream.of(Arguments.of("start", "", 3, "start   "));
    }

    static Stream<Arguments> nullBufferProvider() {
        return Stream.of(Arguments.of(null, 5), Arguments.of("abc", 0), Arguments.of("xyz", -3));
    }

    @Test
    void leftPad_basicPadding() {
        // given
        StringBuilder buf = new StringBuilder();
        String s = "a";
        int desiredLength = 4;
        // when
        SpacePadder.leftPad(buf, s, desiredLength);
        // then
        assertEquals("   a", buf.toString());
    }

    @Test
    void leftPad_nullString() {
        // given
        StringBuilder buf = new StringBuilder();
        String s = null;
        int desiredLength = 2;
        // when
        SpacePadder.leftPad(buf, s, desiredLength);
        // then
        assertEquals("  ", buf.toString());
    }

    @Test
    void leftPad_stringLongerThanDesired() {
        // given
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        // shorter than the string length
        int desiredLength = 2;
        // when
        SpacePadder.leftPad(buf, s, desiredLength);
        // then
        assertEquals(s, buf.toString());
    }

    @Test
    void leftPad_largePadding() {
        // given
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        // 30 spaces + 3 characters
        int desiredLength = 33;
        // when
        SpacePadder.leftPad(buf, s, desiredLength);
        // then
        // 30 spaces
        String expected = "                              abc";
        assertEquals(expected, buf.toString());
    }

    @Test
    void leftPad_zeroDesiredLength() {
        // given
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        int desiredLength = 0;
        // when
        SpacePadder.leftPad(buf, s, desiredLength);
        // then
        assertEquals(s, buf.toString());
    }

    @Test
    void leftPad_negativeDesiredLength() {
        // given
        StringBuilder buf = new StringBuilder();
        String s = "abc";
        int desiredLength = -5;
        // when
        SpacePadder.leftPad(buf, s, desiredLength);
        // then
        // Negative desired length should behave like no padding.
        assertEquals(s, buf.toString());
    }

    @Test
    void leftPad_emptyString() {
        // given
        StringBuilder buf = new StringBuilder();
        String s = "";
        int desiredLength = 5;
        // when
        SpacePadder.leftPad(buf, s, desiredLength);
        // then
        // 5 spaces
        assertEquals("     ", buf.toString());
    }

    @ParameterizedTest(name = "[{index}] Null string, desired={2} → \"{3}\"")
    @MethodSource("nullStringHandlingProvider")
    @DisplayName("Null string handling")
    void leftPad_nullStringHandling(String initialBuf, String s, int desiredLength, String expected) {
        StringBuilder buf = (initialBuf == null) ? null : new StringBuilder(initialBuf);
        SpacePadder.leftPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString());
    }

    @ParameterizedTest(name = "[{index}] Non‑null shorter than desired, s=\"{1}\", desired={2}")
    @MethodSource("nonNullShorterProvider")
    @DisplayName("Non‑null string shorter than desired length")
    void leftPad_nonNullShorter(String initialBuf, String s, int desiredLength, String expected) {
        StringBuilder buf = new StringBuilder(initialBuf);
        SpacePadder.leftPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString());
    }

    @ParameterizedTest(name = "[{index}] Non‑null length ≥ desired, s=\"{1}\", desired={2}")
    @MethodSource("nonNullEqualOrLongerProvider")
    @DisplayName("Non‑null string equal to or longer than desired length")
    void leftPad_nonNullEqualOrLonger(String initialBuf, String s, int desiredLength, String expected) {
        StringBuilder buf = new StringBuilder(initialBuf);
        SpacePadder.leftPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString());
    }

    @ParameterizedTest(name = "[{index}] Buffer pre‑filled, null string, desired={2}")
    @MethodSource("bufferPrefilledNullStringProvider")
    @DisplayName("Buffer pre‑filled with content and null string")
    void leftPad_bufferPrefilledNullString(String initialBuf, String s, int desiredLength, String expected) {
        StringBuilder buf = new StringBuilder(initialBuf);
        SpacePadder.leftPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString());
    }

    @ParameterizedTest(name = "[{index}] Buffer pre‑filled, s=\"{1}\", desired={2}")
    @MethodSource("bufferPrefilledNonNullProvider")
    @DisplayName("Buffer pre‑filled with content and non‑null string needing padding")
    void leftPad_bufferPrefilledNonNull(String initialBuf, String s, int desiredLength, String expected) {
        StringBuilder buf = new StringBuilder(initialBuf);
        SpacePadder.leftPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString());
    }

    @ParameterizedTest(name = "[{index}] Empty string with existing buffer, desired={2}")
    @MethodSource("emptyStringWithBufferProvider")
    @DisplayName("Empty string padding with existing buffer")
    void leftPad_emptyStringWithBuffer(String initialBuf, String s, int desiredLength, String expected) {
        StringBuilder buf = new StringBuilder(initialBuf);
        SpacePadder.leftPad(buf, s, desiredLength);
        assertEquals(expected, buf.toString());
    }

    @ParameterizedTest(name = "[{index}] Null buffer, s=\"{1}\", desired={2}")
    @MethodSource("nullBufferProvider")
    @DisplayName("Null buffer handling – expect NullPointerException")
    void leftPad_nullBuffer(String s, int desiredLength) {
        StringBuilder buf = null;
        assertThrows(NullPointerException.class, () -> SpacePadder.leftPad(buf, s, desiredLength));
    }
}
