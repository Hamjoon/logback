package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Random;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteArrayUtil_toHexString_Test {

    /**
     * Provides arguments for {@link #emptyAndSingleByteCases(byte[], String)}.
     */
    private static Stream<Arguments> emptyAndSingleByteProvider() {
        return Stream.of(// Empty array → empty string
        Arguments.of(new byte[] {}, ""), // 0x00 → "00"
        Arguments.of(new byte[] { 0x00 }, "00"), // 0x0F → "0f" (needs leading zero)
        Arguments.of(new byte[] { 0x0F }, "0f"), // 0x10 → "10"
        Arguments.of(new byte[] { 0x10 }, "10"));
    }

    @Test
    void emptyArrayReturnsEmptyString() {
        byte[] empty = new byte[0];
        assertEquals("", ByteArrayUtil.toHexString(empty), "An empty byte array should produce an empty hex string");
    }

    @Test
    void singleByteValues() {
        // 0x00 -> "00"
        assertEquals("00", ByteArrayUtil.toHexString(new byte[] { 0x00 }));
        // 0x0F -> "0f" (leading zero is added)
        assertEquals("0f", ByteArrayUtil.toHexString(new byte[] { 0x0F }));
        // 0x10 -> "10"
        assertEquals("10", ByteArrayUtil.toHexString(new byte[] { 0x10 }));
        // 0x7F -> "7f"
        assertEquals("7f", ByteArrayUtil.toHexString(new byte[] { 0x7F }));
        // 0x80 (signed byte -128) -> "80"
        assertEquals("80", ByteArrayUtil.toHexString(new byte[] { (byte) 0x80 }));
        // 0xFF (signed byte -1) -> "ff"
        assertEquals("ff", ByteArrayUtil.toHexString(new byte[] { (byte) 0xFF }));
    }

    @Test
    void multipleBytesMixedValues() {
        byte[] data = new byte[] { // "00"
        (byte) 0x00, // "01"
        (byte) 0x01, // "0a"
        (byte) 0x0A, // "10"
        (byte) 0x10, // "7f"
        (byte) 0x7F, // "80"
        (byte) 0x80, // "9a"
        (byte) 0x9A, // "ff"
        (byte) 0xFF };
        String expected = "00010a107f809aff";
        assertEquals(expected, ByteArrayUtil.toHexString(data));
    }

    @Test
    void largeRandomArrayConsistency() {
        // Create a deterministic random byte array
        java.util.Random rnd = new java.util.Random(12345L);
        byte[] randomBytes = new byte[256];
        rnd.nextBytes(randomBytes);
        // Build the expected string using a straightforward reference implementation
        StringBuilder expectedBuilder = new StringBuilder();
        for (byte b : randomBytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() == 1) {
                expectedBuilder.append('0');
            }
            expectedBuilder.append(hex);
        }
        String expected = expectedBuilder.toString();
        assertEquals(expected, ByteArrayUtil.toHexString(randomBytes));
    }

    /**
     * Parameterised test that covers the empty array case and several single‑byte scenarios.
     * The data is driven from {@link #emptyAndSingleByteProvider()} which mirrors the JSON
     * test description.
     */
    @ParameterizedTest(name = "{index}: toHexString({0}) = {1}")
    @MethodSource("emptyAndSingleByteProvider")
    void emptyAndSingleByteCases(byte[] input, String expected) {
        assertEquals(expected, ByteArrayUtil.toHexString(input));
    }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException}.
     * The method iterates over the array, so a null reference triggers the exception
     * before any processing occurs.
     */
    @Test
    void nullInputThrowsNullPointerException() {
        byte[] nullArray = null;
        Executable call = () -> ByteArrayUtil.toHexString(nullArray);
        assertThrows(NullPointerException.class, call, "Passing null should throw NullPointerException");
    }
}
