package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SpacePadder_spacePad_Test {

    static Stream<Arguments> noPaddingNeededProvider() {
        return Stream.of(Arguments.of("", 0, ""));
    }

    static Stream<Arguments> singleByteBitsProvider() {
        return Stream.of(// 1 + 4
        Arguments.of("", 5, " ".repeat(5)), // 1+2+4+8+16
        Arguments.of("", 31, " ".repeat(31)));
    }

    static Stream<Arguments> whileLoopProvider() {
        return Stream.of(Arguments.of("", 32, " ".repeat(32)), Arguments.of("", 33, " ".repeat(33)), Arguments.of("", 64, " ".repeat(64)), Arguments.of("", 45, " ".repeat(45)));
    }

    static Stream<Arguments> powerOfTwoProvider() {
        return Stream.of(Arguments.of("", 1, " ".repeat(1)), Arguments.of("", 2, " ".repeat(2)), Arguments.of("", 4, " ".repeat(4)), Arguments.of("", 8, " ".repeat(8)), Arguments.of("", 16, " ".repeat(16)));
    }

    static Stream<Arguments> combinedWhileAndMaskProvider() {
        return Stream.of(// 32 + 16
        Arguments.of("", 48, " ".repeat(48)), // 32 + 31
        Arguments.of("", 63, " ".repeat(63)), // 3*32 + 4
        Arguments.of("", 100, " ".repeat(100)));
    }

    static Stream<Arguments> negativeLengthProvider() {
        return Stream.of(// -1 => lower five bits all set => 31 spaces
        Arguments.of("", -1, " ".repeat(31)), // -32 => lower five bits zero => no spaces
        Arguments.of("", -32, ""));
    }

    static Stream<Arguments> nonEmptyBuilderProvider() {
        return Stream.of(Arguments.of("abc", 4, "abc" + " ".repeat(4)), Arguments.of("xyz", 33, "xyz" + " ".repeat(33)));
    }

    static Stream<Arguments> largeLengthProvider() {
        return Stream.of(// 4 * 32
        Arguments.of("", 128, " ".repeat(128)), // 6*32 + 8
        Arguments.of("", 200, " ".repeat(200)));
    }

    /**
     * Verify that a length of zero leaves the StringBuilder unchanged.
     */
    @Test
    void spacePad_zeroLength() {
        StringBuilder sb = new StringBuilder("base");
        SpacePadder.spacePad(sb, 0);
        assertEquals("base", sb.toString(), "Appending zero spaces must not modify the buffer");
    }

    /**
     * Verify single‑space padding.
     */
    @Test
    void spacePad_one() {
        StringBuilder sb = new StringBuilder();
        SpacePadder.spacePad(sb, 1);
        assertEquals(" ".repeat(1), sb.toString());
    }

    /**
     * Verify padding for lengths that map directly to entries in the SPACES array.
     */
    @Test
    void spacePad_directArrayEntries() {
        int[] lengths = { 2, 4, 8, 16 };
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(" ".repeat(len), sb.toString(), "Padding of length " + len + " should produce exactly that many spaces");
        }
    }

    /**
     * Verify combination of bits (e.g., 3 = 1 + 2, 5 = 1 + 4).
     */
    @Test
    void spacePad_bitCombinations() {
        int[] lengths = { 3, 5, 6, 7, 15, 31 };
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(" ".repeat(len), sb.toString(), "Padding of length " + len + " should equal " + len + " spaces");
        }
    }

    /**
     * Verify that lengths >= 32 are handled by the while‑loop and the remaining
     * bits are processed afterwards.
     */
    @Test
    void spacePad_lengthsAboveThirtyTwo() {
        int[] lengths = { 32, 33, 47, 64, 100 };
        for (int len : lengths) {
            StringBuilder sb = new StringBuilder();
            SpacePadder.spacePad(sb, len);
            assertEquals(" ".repeat(len), sb.toString(), "Padding of length " + len + " should equal " + len + " spaces");
        }
    }

    /**
     * Verify that a null StringBuilder results in a NullPointerException,
     * mirroring the behaviour of the original implementation (which does not
     * guard against null arguments).
     */
    @Test
    void spacePad_nullStringBuilder() {
        assertThrows(NullPointerException.class, () -> SpacePadder.spacePad(null, 5));
    }

    /**
     * 1. No padding needed **
     */
    @ParameterizedTest(name = "[{index}] length={1}")
    @MethodSource("noPaddingNeededProvider")
    void spacePad_noPaddingNeeded(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "When length is 0 the buffer should stay unchanged");
    }

    /**
     * 2. Single‑byte padding (bits only) **
     */
    @ParameterizedTest(name = "[{index}] length={1}")
    @MethodSource("singleByteBitsProvider")
    void spacePad_singleByteBits(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "Length " + length + " should produce the correct bit‑wise spaces");
    }

    /**
     * 3. While‑loop handling (multiples of 32) **
     */
    @ParameterizedTest(name = "[{index}] length={1}")
    @MethodSource("whileLoopProvider")
    void spacePad_whileLoop(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "Length " + length + " should be padded using the while‑loop and remaining bits");
    }

    /**
     * 4. Null StringBuilder handling **
     */
    @Test
    void spacePad_nullStringBuilderJson() {
        assertThrows(NullPointerException.class, () -> SpacePadder.spacePad(null, 10));
    }

    /**
     * 5. Power‑of‑Two padding **
     */
    @ParameterizedTest(name = "[{index}] length={1}")
    @MethodSource("powerOfTwoProvider")
    void spacePad_powerOfTwo(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "Power‑of‑two length " + length + " should produce exactly that many spaces");
    }

    /**
     * 6. Combined while‑loop and bit‑mask **
     */
    @ParameterizedTest(name = "[{index}] length={1}")
    @MethodSource("combinedWhileAndMaskProvider")
    void spacePad_combinedWhileAndMask(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "Length " + length + " should be padded by 32‑chunks plus remaining bits");
    }

    /**
     * 7. Negative length handling **
     */
    @ParameterizedTest(name = "[{index}] length={1}")
    @MethodSource("negativeLengthProvider")
    void spacePad_negativeLength(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "Negative length " + length + " should be interpreted via low‑order bits");
    }

    /**
     * 8. Appending to non‑empty StringBuilder **
     */
    @ParameterizedTest(name = "[{index}] init=\"{0}\" length={1}")
    @MethodSource("nonEmptyBuilderProvider")
    void spacePad_nonEmptyBuilder(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "Existing content must be preserved and spaces appended");
    }

    /**
     * 9. Large length multiple loops **
     */
    @ParameterizedTest(name = "[{index}] length={1}")
    @MethodSource("largeLengthProvider")
    void spacePad_largeLengths(String initial, int length, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        SpacePadder.spacePad(sb, length);
        assertEquals(expected, sb.toString(), "Length " + length + " should be padded correctly even for many 32‑chunks");
    }
}
