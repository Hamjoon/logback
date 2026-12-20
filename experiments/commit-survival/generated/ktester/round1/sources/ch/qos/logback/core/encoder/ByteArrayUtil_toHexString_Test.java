package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are needed but keeping the annotation as in the template
@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_toHexString_Test {

    /**
     * Helper that builds the expected hex string using the same formatting
     * rules as {@link ByteArrayUtil#toHexString(byte[])}.
     */
    private String expectedHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xFF));
        }
        return sb.toString();
    }

    private static Stream<Arguments> provideSingleDigitValues() {
        return Stream.of(Arguments.of(new byte[] { 0, 5, 10, 15 }, "00050a0f", "All bytes are in the range 0x00‑0x0F, therefore each hexadecimal representation has length 1 and the method must prepend a leading ‘0’."));
    }

    private static Stream<Arguments> provideMultiDigitValues() {
        return Stream.of(Arguments.of(new byte[] { 16, 127, (byte) -128, (byte) -1 }, "107f80ff", "All bytes are >= 0x10, so each hexadecimal string already has length 2. No extra characters must be added."));
    }

    private static Stream<Arguments> provideMixedValues() {
        return Stream.of(Arguments.of(new byte[] { 0, 15, 16, (byte) -85 }, "000f10ab", "Array contains both single‑digit (0x00, 0x0F) and multi‑digit (0x10, 0xAB) bytes."));
    }

    private static Stream<Arguments> provideEmptyArray() {
        return Stream.of(Arguments.of(new byte[] {}, "", "When the input array has length 0 the loop body is never executed and the method should return an empty string."));
    }

    private static Stream<Arguments> provideSingleByteEdgeValues() {
        return Stream.of(Arguments.of(new byte[] { 0 }, "00", "Single byte 0x00 should be represented with a leading zero."), Arguments.of(new byte[] { 1 }, "01", "Single byte 0x01 requires a leading zero."), Arguments.of(new byte[] { 15 }, "0f", "Single byte 0x0F (decimal 15) is a single‑digit hex value."), Arguments.of(new byte[] { 16 }, "10", "Single byte 0x10 (decimal 16) already has two hex digits."), Arguments.of(new byte[] { (byte) -1 }, "ff", "Byte -1 corresponds to 0xFF."));
    }

    private static Stream<Arguments> provideAllZeroBytes() {
        return Stream.of(Arguments.of(new byte[] { 0, 0, 0, 0 }, "00000000", "Array of four 0x00 bytes; each needs a leading zero."));
    }

    private static Stream<Arguments> provideAllNegativeBytes() {
        return Stream.of(Arguments.of(new byte[] { (byte) -1, (byte) -2, (byte) -3, (byte) -128 }, "fffefd80", "Negative bytes are masked to unsigned values: -1→FF, -2→FE, -3→FD, -128→80."));
    }

    private static Stream<Arguments> provideLetterSingleDigits() {
        return Stream.of(Arguments.of(new byte[] { 10, 11, 12, 13 }, "0a0b0c0d", "Bytes 0x0A‑0x0D each produce a single‑digit hex character (a‑d); a leading zero is required for each."));
    }

    private static Stream<Arguments> provideHighValueBytes() {
        return Stream.of(Arguments.of(new byte[] { (byte) 240, (byte) -1 }, "f0ff", "0xF0 (240) and 0xFF (-1) are already two‑digit hex values."));
    }

    private static Stream<Arguments> provideLargeSequentialRange() {
        return Stream.of(Arguments.of(new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15 }, "000102030405060708090a0b0c0d0e0f", "Covers the full set of single‑digit hex values (0x00‑0x0F)."));
    }

    @Test
    void emptyArray_returnsEmptyString() {
        // given
        byte[] empty = new byte[0];
        // when
        String hex = ByteArrayUtil.toHexString(empty);
        // then
        assertEquals("", hex, "Hex string of an empty array should be empty");
    }

    @Test
    void singleByteValues_areConvertedCorrectly() {
        // given
        byte[] data = new byte[] { 0x00, 0x01, 0x0A, 0x0F, 0x10, (byte) 0xFF };
        // when
        String hex = ByteArrayUtil.toHexString(data);
        // then
        assertEquals(expectedHexString(data), hex);
    }

    @Test
    void multipleBytes_areConvertedInOrder() {
        // given
        byte[] data = new byte[16];
        for (int i = 0; i < data.length; i++) {
            // 0x00, 0x01, … 0x0F
            data[i] = (byte) i;
        }
        // when
        String hex = ByteArrayUtil.toHexString(data);
        // then
        assertEquals(expectedHexString(data), hex);
    }

    @Test
    void randomByteArrays_consistencyCheck() {
        // given
        java.util.Random rnd = new java.util.Random(12345);
        for (int size = 1; size <= 32; size++) {
            byte[] data = new byte[size];
            rnd.nextBytes(data);
            // when
            String hex = ByteArrayUtil.toHexString(data);
            // then
            assertEquals(expectedHexString(data), hex, "Hex conversion failed for random array of size " + size);
        }
    }

    @Test
    void negativeByteValues_areHandledAsUnsigned() {
        // given
        byte[] data = new byte[] { (byte) -1, (byte) -128, (byte) -2 };
        // when
        String hex = ByteArrayUtil.toHexString(data);
        // then
        assertEquals(expectedHexString(data), hex);
    }

    // ---- 1. Single‑digit hex values (needs leading zero) --------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSingleDigitValues")
    void toHexString_singleDigitValues(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 2. Multi‑digit hex values (no leading zero needed) -----------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideMultiDigitValues")
    void toHexString_multiDigitValues(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 3. Mixed single‑ and multi‑digit values ----------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideMixedValues")
    void toHexString_mixedValues(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 4. Empty byte array ------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideEmptyArray")
    void toHexString_emptyArray(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 5. Null input handling (expect NPE) --------------------------------
    @Test
    void toHexString_nullInput_throwsNPE() {
        // given
        byte[] ba = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ByteArrayUtil.toHexString(ba), "The method does not perform a null‑check; passing null must raise a NullPointerException.");
    }

    // ---- 6. Single‑byte edge values -----------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSingleByteEdgeValues")
    void toHexString_singleByteEdgeValues(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 7. All zero bytes --------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideAllZeroBytes")
    void toHexString_allZeroBytes(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 8. All negative bytes (except -1) -----------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideAllNegativeBytes")
    void toHexString_allNegativeBytes(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 9. Multiple single‑digit hex values (letters a‑f) -------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideLetterSingleDigits")
    void toHexString_letterSingleDigits(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 10. High‑value bytes without leading zero ---------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideHighValueBytes")
    void toHexString_highValueBytes(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }

    // ---- 11. Large sequential range (0‑15) ----------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideLargeSequentialRange")
    void toHexString_largeSequentialRange(byte[] ba, String expected, String description) {
        assertEquals(expected, ByteArrayUtil.toHexString(ba), description);
    }
}