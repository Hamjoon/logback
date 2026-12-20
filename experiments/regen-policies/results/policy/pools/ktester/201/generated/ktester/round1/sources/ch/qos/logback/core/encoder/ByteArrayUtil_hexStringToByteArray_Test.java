package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_hexStringToByteArray_Test {

    /**
     * Converts an {@code int[]} containing signed byte values (‑128..127)
     * into a {@code byte[]} for easier assertion handling.
     */
    private static byte[] intsToBytes(int[] ints) {
        byte[] bytes = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            bytes[i] = (byte) ints[i];
        }
        return bytes;
    }

    static Stream<Arguments> validHexStringProvider() {
        return Stream.of(// Even‑length uppercase hex string
        Arguments.of("0A1B2C", intsToBytes(new int[] { 10, 27, 44 })), // Lower‑case hex characters (signed byte values)
        Arguments.of("ff00aa", intsToBytes(new int[] { -1, 0, -86 })), // Empty string → empty array
        Arguments.of("", new byte[0]), // Odd‑length string – trailing character is ignored (floor(len/2) pairs)
        Arguments.of("ABC", intsToBytes(new int[] { 0xAB })), // Mixed‑case digits
        Arguments.of("aBcDeF01", intsToBytes(new int[] { 0xAB, 0xCD, 0xEF, 0x01 })), // Single‑character string → empty array (len/2 == 0)
        Arguments.of("F", new byte[0]), // Odd‑length where first pair is valid
        Arguments.of("0A1", intsToBytes(new int[] { 0x0A })), // All zeroes
        Arguments.of("0000", intsToBytes(new int[] { 0, 0 })), // Positive and negative signed bytes
        Arguments.of("7F80", intsToBytes(new int[] { 127, -128 })), // All FF bytes (should become -1)
        Arguments.of("FFFFFFFF", intsToBytes(new int[] { -1, -1, -1, -1 })));
    }

    static Stream<Arguments> invalidHexStringProvider() {
        return Stream.of(// Non‑hex characters
        Arguments.of("GG", NumberFormatException.class), // Null input
        Arguments.of(null, NullPointerException.class), // Space inside string
        Arguments.of("0A 1B", NumberFormatException.class), // Tab character before a pair
        Arguments.of("\tFF", NumberFormatException.class), // Invalid character inside a valid‑length pair
        Arguments.of("0G", NumberFormatException.class), // Unicode character outside hex range
        Arguments.of("é1", NumberFormatException.class));
    }

    @Test
    void shouldConvertEvenLengthHexStringToCorrectByteArray() {
        // GIVEN
        // 4 bytes: 0x00, 0xFF, 0x7A, 0x3C
        String hex = "00FF7A3C";
        byte[] expected = new byte[] { 0x00, (byte) 0xFF, 0x7A, 0x3C };
        // WHEN
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        // THEN
        assertArrayEquals(expected, actual, "The byte array produced from a valid hex string is incorrect");
    }

    @Test
    void shouldReturnEmptyArrayWhenInputIsEmptyString() {
        // GIVEN
        String hex = "";
        byte[] expected = new byte[0];
        // WHEN
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        // THEN
        assertArrayEquals(expected, actual, "Empty input string should yield an empty byte array");
    }

    @Test
    void shouldThrowStringIndexOutOfBoundsExceptionForOddLengthString() {
        // GIVEN
        // length 3 – not a multiple of 2
        String oddHex = "ABC";
        // WHEN / THEN
        assertThrows(StringIndexOutOfBoundsException.class, () -> ByteArrayUtil.hexStringToByteArray(oddHex), "An odd‑length hex string should cause StringIndexOutOfBoundsException");
    }

    @Test
    void shouldThrowNumberFormatExceptionForInvalidHexCharacters() {
        // GIVEN
        // 'G' is not a valid hex digit
        String invalidHex = "GG";
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> ByteArrayUtil.hexStringToByteArray(invalidHex), "Invalid hex characters must trigger NumberFormatException");
    }

    @Test
    void shouldHandleMixedCaseHexDigits() {
        // GIVEN
        String mixedCaseHex = "aBcDeF01";
        byte[] expected = new byte[] { (byte) 0xAB, (byte) 0xCD, (byte) 0xEF, 0x01 };
        // WHEN
        byte[] actual = ByteArrayUtil.hexStringToByteArray(mixedCaseHex);
        // THEN
        assertArrayEquals(expected, actual, "Hex conversion must be case‑insensitive");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenInputIsNull() {
        // GIVEN
        String nullHex = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayUtil.hexStringToByteArray(nullHex), "Passing null should result in NullPointerException");
    }

    @ParameterizedTest(name = "[Valid] \"{0}\" → {1}")
    @MethodSource("validHexStringProvider")
    void shouldConvertValidHexStrings(String hex, byte[] expected) {
        // WHEN
        byte[] actual = ByteArrayUtil.hexStringToByteArray(hex);
        // THEN
        assertArrayEquals(expected, actual, () -> "Conversion of valid hex string \"" + hex + "\" produced unexpected result");
    }

    @ParameterizedTest(name = "[Invalid] \"{0}\" → {1}")
    @MethodSource("invalidHexStringProvider")
    void shouldThrowExpectedExceptionForInvalidInput(String hex, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> ByteArrayUtil.hexStringToByteArray(hex), () -> "Expected " + expectedException.getSimpleName() + " for input \"" + hex + "\"");
    }

    @Test
    void shouldHandleVeryLargeEvenLengthHexString() {
        // GIVEN: 100‑character string (50 bytes) consisting of repeated "01"
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 50; i++) {
            sb.append("01");
        }
        String largeHex = sb.toString();
        byte[] expected = new byte[50];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = 0x01;
        }
        // WHEN
        byte[] actual = ByteArrayUtil.hexStringToByteArray(largeHex);
        // THEN
        assertArrayEquals(expected, actual, "Large hex string conversion did not produce the expected byte array");
    }
}
