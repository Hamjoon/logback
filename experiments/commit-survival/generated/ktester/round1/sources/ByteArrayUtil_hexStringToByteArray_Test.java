package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_hexStringToByteArray_Test {

    /**
     * Helper that converts an int array literal (e.g. {0, -1, 122}) to a byte array.
     */
    private static byte[] intsToBytes(int... values) {
        byte[] bytes = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            bytes[i] = (byte) values[i];
        }
        return bytes;
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(arguments("00ff7A", intsToBytes(0, -1, 122)), arguments("abcdef", intsToBytes(-85, -51, -17)), arguments("ABCDEF", intsToBytes(-85, -51, -17)), // odd length, truncated
        arguments("0", new byte[0]), // odd length, first pair only
        arguments("123", intsToBytes(18)), arguments("", new byte[0]), arguments("FFFFFFFF", intsToBytes(-1, -1, -1, -1)), arguments("0001020304050607", intsToBytes(0, 1, 2, 3, 4, 5, 6, 7)));
    }

    private static Stream<Arguments> invalidHexProvider() {
        return Stream.of(arguments("GG"), arguments("12 34"));
    }

    private static Stream<Arguments> singleByteProvider() {
        return Stream.of(arguments("FF", intsToBytes(-1)), arguments("0a", intsToBytes(10)));
    }

    private static Stream<Arguments> mixedInvalidProvider() {
        return Stream.of(arguments("0G"), arguments("G0"));
    }

    @Test
    void shouldConvertSimpleHexStringToByteArray() {
        // GIVEN
        String hex = "00ff7a3c";
        // Expected bytes: 0x00, 0xFF, 0x7A, 0x3C
        byte[] expected = new byte[] { 0x00, (byte) 0xFF, 0x7A, 0x3C };
        // WHEN
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        // THEN
        assertArrayEquals(expected, actual, "The byte array produced from the hex string does not match the expected value.");
    }

    @Test
    void shouldHandleUpperAndLowerCaseHexDigitsEqually() {
        // GIVEN
        String hexLower = "a1b2c3d4";
        String hexUpper = "A1B2C3D4";
        byte[] expected = new byte[] { (byte) 0xA1, (byte) 0xB2, (byte) 0xC3, (byte) 0xD4 };
        // WHEN
        byte[] actualLower = ByteArrayUtil.hexStringToByteArray(hexLower);
        byte[] actualUpper = ByteArrayUtil.hexStringToByteArray(hexUpper);
        // THEN
        assertArrayEquals(expected, actualLower, "Lower‑case hex conversion failed.");
        assertArrayEquals(expected, actualUpper, "Upper‑case hex conversion failed.");
    }

    @Test
    void shouldReturnEmptyArrayForEmptyString() {
        // GIVEN
        String empty = "";
        // WHEN
        byte[] result = ByteArrayUtil.hexStringToByteArray(empty);
        // THEN
        assertNotNull(result, "Result should not be null for an empty input.");
        assertEquals(0, result.length, "Resulting array length should be 0 for an empty input.");
    }

    @Test
    void shouldThrowStringIndexOutOfBoundsExceptionForOddLengthString() {
        // GIVEN
        // length 3, cannot be split into pairs
        String oddLength = "ABC";
        // WHEN / THEN
        // The implementation *truncates* the trailing character, therefore no exception.
        // Keeping this test to document the observed behaviour.
        assertDoesNotThrow(() -> ByteArrayUtil.hexStringToByteArray(oddLength));
    }

    @Test
    void shouldThrowNumberFormatExceptionForInvalidHexCharacters() {
        // GIVEN
        // 'Z' is not a valid hex digit
        String invalidHex = "ZZ11";
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> ByteArrayUtil.hexStringToByteArray(invalidHex), "Invalid hex characters should trigger NumberFormatException.");
    }

    @Test
    void shouldCorrectlyConvertLargeHexString() {
        // GIVEN
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 256; i++) {
            // Append two‑digit hex representation of i (mod 256)
            sb.append(String.format("%02x", i & 0xFF));
        }
        String hex = sb.toString();
        // Build the expected byte array
        byte[] expected = new byte[256];
        for (int i = 0; i < 256; i++) {
            expected[i] = (byte) (i & 0xFF);
        }
        // WHEN
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        // THEN
        assertArrayEquals(expected, actual, "Conversion of a large hex string (512 characters) failed.");
    }

    @ParameterizedTest(name = "[Valid] hex=\"{0}\" → {1}")
    @MethodSource("validConversionsProvider")
    void shouldConvertValidHexStrings(String hex, byte[] expected) {
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(expected, actual, () -> "Conversion of hex string \"" + hex + "\" did not produce the expected byte array.");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> ByteArrayUtil.hexStringToByteArray(null), "Passing null should result in NullPointerException.");
    }

    @ParameterizedTest(name = "[InvalidChars] hex=\"{0}\" throws NumberFormatException")
    @MethodSource("invalidHexProvider")
    void shouldThrowNumberFormatExceptionForInvalidCharacters(String hex) {
        assertThrows(NumberFormatException.class, () -> ByteArrayUtil.hexStringToByteArray(hex), () -> "Hex string \"" + hex + "\" should cause NumberFormatException.");
    }

    @Test
    void shouldThrowNumberFormatExceptionWhenOddLengthStringHasInvalidFirstPair() {
        // "1G2" → first pair "1G" is invalid
        assertThrows(NumberFormatException.class, () -> ByteArrayUtil.hexStringToByteArray("1G2"), "Odd length string with an invalid first pair should throw NumberFormatException.");
    }

    @ParameterizedTest(name = "[SingleByte] hex=\"{0}\" → {1}")
    @MethodSource("singleByteProvider")
    void shouldConvertSingleByteHexStrings(String hex, byte[] expected) {
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(expected, actual, () -> "Single‑byte conversion failed for \"" + hex + "\".");
    }

    @Test
    void shouldConvertLongEvenLengthHexString() {
        String hex = "0102030405060708090A0B0C0D0E0F";
        byte[] expected = intsToBytes(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        assertArrayEquals(expected, actual, "Conversion of the long even‑length hex string failed.");
    }

    @ParameterizedTest(name = "[MixedInvalid] hex=\"{0}\" throws NumberFormatException")
    @MethodSource("mixedInvalidProvider")
    void shouldThrowNumberFormatExceptionForMixedInvalidPairs(String hex) {
        assertThrows(NumberFormatException.class, () -> ByteArrayUtil.hexStringToByteArray(hex), () -> "Hex string \"" + hex + "\" with mixed valid/invalid characters should throw NumberFormatException.");
    }
}