package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_toHexString_Test {

    /**
     * Provides the data set extracted from the JSON specification.
     *
     * <p>Each {@link Arguments} instance contains:
     * <ul>
     *   <li>a {@code byte[]} input named {@code ba}</li>
     *   <li>the expected lower‑case hexadecimal {@code String}</li>
     *   <li>a description used only for readability inside the test method</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> normalConversionCases() {
        return Stream.of(// Single byte whose hex representation is a single character ('a').
        // Expected to be padded with a leading zero -> "0a".
        Arguments.of(new byte[] { (byte) 0x0A }, "0a", "single byte 0x0A (needs padding)"), // Single byte whose hex representation already has two characters ('ff').
        // No padding required.
        Arguments.of(new byte[] { (byte) 0xFF }, "ff", "single byte 0xFF (no padding)"), // Multiple bytes covering both branches:
        // 0x00 and 0x0F need a leading zero, 0x10 and 0xAB do not.
        Arguments.of(new byte[] { (byte) 0x00, (byte) 0x0F, (byte) 0x10, (byte) 0xAB }, "000f10ab", "mixed bytes 0x00,0x0F,0x10,0xAB"), // Empty array – the loop is never entered and the method should return an empty string.
        Arguments.of(new byte[] {}, "", "empty array"));
    }

    @Test
    void shouldReturnEmptyStringForEmptyArray() {
        // given
        byte[] empty = new byte[0];
        // when
        String hex = ByteArrayUtil.toHexString(empty);
        // then
        assertEquals("", hex, "Hex string of an empty array must be empty");
    }

    @Test
    void shouldConvertSingleByteCorrectly() {
        // given
        // 10 decimal
        byte[] oneByte = new byte[] { (byte) 0x0A };
        // when
        String hex = ByteArrayUtil.toHexString(oneByte);
        // then
        assertEquals("0a", hex);
    }

    @Test
    void shouldPadSingleByteWithLeadingZeroWhenNeeded() {
        // given
        // 5 decimal
        byte[] oneByte = new byte[] { (byte) 0x05 };
        // when
        String hex = ByteArrayUtil.toHexString(oneByte);
        // then
        assertEquals("05", hex);
    }

    @Test
    void shouldHandleNegativeSignedBytesCorrectly() {
        // given
        // -1 in signed byte is 0xFF, -128 is 0x80
        byte[] bytes = new byte[] { (byte) -1, (byte) -128 };
        // when
        String hex = ByteArrayUtil.toHexString(bytes);
        // then
        assertEquals("ff80", hex);
    }

    @Test
    void shouldConvertMultipleBytesInOrder() {
        // given
        byte[] bytes = new byte[] { (byte) 0x00, (byte) 0x01, (byte) 0x0F, (byte) 0x10, (byte) 0x7F, (byte) 0x80, (byte) 0xFF };
        // when
        String hex = ByteArrayUtil.toHexString(bytes);
        // then
        // Expected: 00 01 0f 10 7f 80 ff -> concatenated without spaces
        assertEquals("00010f107f80ff", hex);
    }

    @Test
    void shouldBeIdempotentWhenRoundTrippingThroughHexString() {
        // given
        byte[] original = new byte[16];
        for (int i = 0; i < original.length; i++) {
            // 0x00 .. 0x0F
            original[i] = (byte) i;
        }
        // when
        String hex = ByteArrayUtil.toHexString(original);
        byte[] roundTrip = ByteArrayUtil.hexStringToByteArray(hex);
        // then
        assertArrayEquals(original, roundTrip, "Converting to hex string and back must yield the original array");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalConversionCases")
    void shouldConvertByteArrayToHexString_AsDefinedInJson(byte[] ba, String expected, String description) {
        // when
        String actual = ByteArrayUtil.toHexString(ba);
        // then
        assertEquals(expected, actual, () -> "Hex conversion failed for case: " + description);
    }
}
