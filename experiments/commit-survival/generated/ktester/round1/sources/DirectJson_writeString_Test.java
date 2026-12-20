package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeString_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DirectJson instance with a clean buffer.
        directJson = new DirectJson();
    }

    /**
     * Helper that converts the byte array returned by {@code flush()}
     * into a trimmed UTF‑8 string for easier assertion.
     */
    private static String asString(byte[] data) {
        return new String(data, StandardCharsets.UTF_8).trim();
    }

    /**
     * Parses a string like "[0x22, 0x61, 0x62]" into a byte array.
     */
    private static byte[] parseHexByteArray(String hexArray) {
        // remove brackets and whitespace
        String trimmed = hexArray.replaceAll("[\\[\\]\\s]", "");
        if (trimmed.isEmpty()) {
            return new byte[0];
        }
        String[] parts = trimmed.split(",");
        byte[] result = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.startsWith("0x") || part.startsWith("0X")) {
                result[i] = (byte) Integer.parseInt(part.substring(2), 16);
            } else {
                result[i] = Byte.parseByte(part);
            }
        }
        return result;
    }

    private static Stream<Arguments> provideWriteStringCases() {
        List<Arguments> args = new ArrayList<>();
        // ---- normal strings -------------------------------------------------
        args.add(Arguments.of("abc", "[0x22, 0x61, 0x62, 0x63, 0x22, 0x2C]", "Writes a simple ASCII string"));
        args.add(Arguments.of("", "[0x22, 0x22, 0x2C]", "Writes an empty string"));
        args.add(Arguments.of("éø", "[0x22, 0xC3, 0xA9, 0xC3, 0xB8, 0x22, 0x2C]", "Writes a string containing non‑ASCII Unicode characters"));
        args.add(Arguments.of("a\"b", "[0x22, 0x61, 0x5C, 0x22, 0x62, 0x22, 0x2C]", "Writes a string that already contains an escaped quote character"));
        // ---- special characters ---------------------------------------------
        args.add(Arguments.of("\n", "[0x22, 0x0A, 0x22, 0x2C]", "Writes a string containing a newline character"));
        args.add(Arguments.of("\t", "[0x22, 0x09, 0x22, 0x2C]", "Writes a string containing a tab character"));
        args.add(Arguments.of("\\", "[0x22, 0x5C, 0x22, 0x2C]", "Writes a string consisting of a single backslash"));
        args.add(Arguments.of("😀", "[0x22, 0xF0, 0x9F, 0x98, 0x80, 0x22, 0x2C]", "Writes a string containing a surrogate‑pair emoji"));
        // ---- mixed ASCII and control characters -----------------------------
        args.add(Arguments.of("a\nb\tc", "[0x22, 0x61, 0x0A, 0x62, 0x09, 0x63, 0x22, 0x2C]", "Writes a string with mixed normal, newline and tab characters"));
        // ---- large string (1000 'a's) --------------------------------------
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) sb.append('a');
        String large = sb.toString();
        // Build expected hex: 0x22, then 0x61 repeated 1000 times, then 0x22, 0x2C
        StringBuilder expectedBuilder = new StringBuilder("[0x22");
        for (int i = 0; i < 1000; i++) expectedBuilder.append(", 0x61");
        expectedBuilder.append(", 0x22, 0x2C]");
        args.add(Arguments.of(large, expectedBuilder.toString(), "Writes a very long string (1000 'a' characters)"));
        return args.stream();
    }

    /**
     * Helper that formats a byte array as a hex list for debugging.
     */
    private static String asHex(byte[] data) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < data.length; i++) {
            sb.append(String.format("0x%02X", data[i]));
            if (i < data.length - 1)
                sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }

    @Test
    @DisplayName("writeString should surround a normal string with quotes and a trailing comma")
    void writeString_normalString() {
        // given
        String input = "hello";
        // when
        directJson.writeString(input);
        byte[] result = directJson.flush();
        // then
        assertEquals("\"hello\",", asString(result));
    }

    @Test
    @DisplayName("writeString should correctly handle an empty string")
    void writeString_emptyString() {
        // given
        String input = "";
        // when
        directJson.writeString(input);
        byte[] result = directJson.flush();
        // then
        assertEquals("\"\",", asString(result));
    }

    @Test
    @DisplayName("writeString should preserve special characters inside the string")
    void writeString_specialCharacters() {
        // given
        String input = "line1\nline2\t\"quote\"";
        // when
        directJson.writeString(input);
        byte[] result = directJson.flush();
        // then
        // The raw characters are written unchanged; JSON escaping is not performed here.
        assertEquals("\"line1\nline2\t\"quote\"\",", asString(result));
    }

    @Test
    @DisplayName("writeString called multiple times appends correctly")
    void writeString_multipleCalls() {
        // given
        String first = "first";
        String second = "second";
        // when
        directJson.writeString(first);
        directJson.writeString(second);
        byte[] result = directJson.flush();
        // then
        assertEquals("\"first\",\"second\",", asString(result));
    }

    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("provideWriteStringCases")
    void writeString_parameterised(String input, String expectedHex, String description) {
        // given
        // (input may be null – handled in a separate test)
        // when
        directJson.writeString(input);
        byte[] result = directJson.flush();
        // then
        byte[] expected = parseHexByteArray(expectedHex);
        assertArrayEquals(expected, result, () -> "Failed case: " + description + "\nExpected: " + expectedHex + "\nActual  : " + asHex(result));
    }

    /* --------------------------------------------------------------
     *  Null input test
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("writeString(null) should throw NullPointerException")
    void writeString_nullInput() {
        assertThrows(NullPointerException.class, () -> directJson.writeString(null), "Passing null must result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Verify that checkSpace is called with the correct size for a
     *  large payload.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("checkSpace is invoked with (length+3) for a large string")
    void writeString_checkSpaceInvocation() {
        // Build a large string (1000 'a's)
        StringBuilder sb = new StringBuilder(1000);
        for (int i = 0; i < 1000; i++) sb.append('a');
        String large = sb.toString();
        // Spy on the DirectJson instance to verify internal call
        DirectJson spy = Mockito.spy(new DirectJson());
        // when
        spy.writeString(large);
        // force any lazy actions
        spy.flush();
        // then
        // Expected size = string length + 3 (opening quote, closing quote, comma)
        int expectedSize = large.length() + 3;
        Mockito.verify(spy, Mockito.times(1)).checkSpace(expectedSize);
    }

    /* --------------------------------------------------------------
     *  Null internal buffer test (using reflection)
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("writeString should throw NullPointerException when internal buffer is null")
    void writeString_nullInternalBuffer() throws Exception {
        // Use reflection to set the private 'buffer' field to null
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        // The method will attempt to invoke buffer.put(...) and should throw NPE
        assertThrows(NullPointerException.class, () -> directJson.writeString("test"), "When the internal buffer is null a NullPointerException must be thrown");
    }
}
