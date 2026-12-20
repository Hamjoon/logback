package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_encodeString_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a new DummyEncoder with default state (charset == null)
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the reference – not strictly required but keeps the pattern clear.
        encoder = null;
    }

    /**
     * Helper that converts a string to a byte array using the supplied charset
     *  (or the platform default when the charset is {@code null}).
     */
    private static byte[] toBytes(String s, Charset charset) {
        return (charset == null) ? s.getBytes() : s.getBytes(charset);
    }

    static Stream<Arguments> nullCharsetProvider() {
        return Stream.of(Arguments.of("hello"), // Japanese Hiragana
        Arguments.of("こんにちは"), // empty string
        Arguments.of(""), // emoji (surrogate pair)
        Arguments.of("😀"));
    }

    static Stream<Arguments> utf8Provider() {
        return Stream.of(Arguments.of("hello"), Arguments.of("こんにちは"));
    }

    static Stream<Arguments> iso88591Provider() {
        return Stream.of(// contains 'é' (0xE9)
        Arguments.of("café"), // pure ASCII
        Arguments.of("hello"));
    }

    static Stream<Arguments> utf16Provider() {
        return Stream.of(Arguments.of("hello"), // empty string – should yield only BOM
        Arguments.of(""));
    }

    static Stream<Arguments> utf16leProvider() {
        return Stream.of(Arguments.of("hello"), // empty string – no bytes expected
        Arguments.of(""));
    }

    static Stream<Arguments> usAsciiProvider() {
        return Stream.of(Arguments.of("hello"), // 'é' not representable → replaced by '?'
        Arguments.of("café"));
    }

    @Test
    @DisplayName("encodeString uses platform default charset when charset is null")
    void encodeString_usesDefaultCharset_whenCharsetIsNull() {
        // GIVEN
        String input = "plain‑text";
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        // platform default charset
        byte[] expected = input.getBytes();
        assertArrayEquals(expected, actual, "When charset is null, encodeString should delegate to String#getBytes()");
    }

    @Test
    @DisplayName("encodeString uses the configured charset when charset is non‑null")
    void encodeString_usesConfiguredCharset_whenCharsetIsSet() {
        // GIVEN
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        // contains a non‑ASCII character
        String input = "café";
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        byte[] expected = input.getBytes(utf8);
        assertArrayEquals(expected, actual, "When charset is set, encodeString must use the supplied charset");
    }

    @Test
    @DisplayName("encodeString correctly encodes an empty string regardless of charset")
    void encodeString_encodesEmptyString() {
        // GIVEN
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        String input = "";
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        assertEquals(0, actual.length, "Encoding an empty string should yield a zero‑length byte array");
    }

    @ParameterizedTest(name = "[{index}] null‑charset – input=''{0}''")
    @MethodSource("nullCharsetProvider")
    @DisplayName("encodeString – charset null branch")
    void encodeString_nullCharsetBranch(String input) {
        // GIVEN – charset already null (default state)
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        byte[] expected = toBytes(input, null);
        assertArrayEquals(expected, actual, () -> "Expected bytes using platform default charset for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] UTF‑8 – input=''{0}''")
    @MethodSource("utf8Provider")
    @DisplayName("encodeString – charset UTF‑8")
    void encodeString_utf8Charset(String input) {
        encoder.setCharset(StandardCharsets.UTF_8);
        byte[] actual = encoder.encodeString(input);
        byte[] expected = toBytes(input, StandardCharsets.UTF_8);
        assertArrayEquals(expected, actual, () -> "UTF‑8 encoding mismatch for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] ISO‑8859‑1 – input=''{0}''")
    @MethodSource("iso88591Provider")
    @DisplayName("encodeString – charset ISO‑8859‑1")
    void encodeString_iso88591Charset(String input) {
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        byte[] actual = encoder.encodeString(input);
        byte[] expected = toBytes(input, StandardCharsets.ISO_8859_1);
        assertArrayEquals(expected, actual, () -> "ISO‑8859‑1 encoding mismatch for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] UTF‑16 – input=''{0}''")
    @MethodSource("utf16Provider")
    @DisplayName("encodeString – charset UTF‑16 (with BOM)")
    void encodeString_utf16Charset(String input) {
        encoder.setCharset(StandardCharsets.UTF_16);
        byte[] actual = encoder.encodeString(input);
        byte[] expected = toBytes(input, StandardCharsets.UTF_16);
        assertArrayEquals(expected, actual, () -> "UTF‑16 (with BOM) encoding mismatch for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] UTF‑16LE – input=''{0}''")
    @MethodSource("utf16leProvider")
    @DisplayName("encodeString – charset UTF‑16LE (no BOM)")
    void encodeString_utf16leCharset(String input) {
        encoder.setCharset(StandardCharsets.UTF_16LE);
        byte[] actual = encoder.encodeString(input);
        byte[] expected = toBytes(input, StandardCharsets.UTF_16LE);
        assertArrayEquals(expected, actual, () -> "UTF‑16LE encoding mismatch for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] US‑ASCII – input=''{0}''")
    @MethodSource("usAsciiProvider")
    @DisplayName("encodeString – charset US‑ASCII")
    void encodeString_usAsciiCharset(String input) {
        encoder.setCharset(StandardCharsets.US_ASCII);
        byte[] actual = encoder.encodeString(input);
        byte[] expected = toBytes(input, StandardCharsets.US_ASCII);
        assertArrayEquals(expected, actual, () -> "US‑ASCII encoding mismatch for input: " + input);
    }

    @Test
    @DisplayName("ISO‑8859‑1 – unmappable characters are replaced by '?'")
    void encodeString_iso88591Unmappable() {
        encoder.setCharset(StandardCharsets.ISO_8859_1);
        // Chinese characters
        String input = "你好";
        byte[] actual = encoder.encodeString(input);
        byte[] expected = toBytes(input, StandardCharsets.ISO_8859_1);
        assertArrayEquals(expected, actual, "Unmappable characters should be replaced by '?' (0x3F) in ISO‑8859‑1");
    }

    @Test
    @DisplayName("encodeString throws NullPointerException when input is null")
    void encodeString_nullInput_throwsNPE() {
        // GIVEN
        // charset does not matter
        encoder.setCharset(StandardCharsets.UTF_8);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encodeString(null), "Passing null to encodeString must result in NullPointerException");
    }

    @Test
    @DisplayName("After setting a charset, resetting it to null makes encodeString use the platform default")
    void encodeString_resetCharsetToNull() {
        // GIVEN
        // set a non‑null charset first
        encoder.setCharset(StandardCharsets.UTF_8);
        // reset to null
        encoder.setCharset(null);
        String input = "test";
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // platform default charset
        byte[] expected = input.getBytes();
        // THEN
        assertArrayEquals(expected, actual, "After resetting charset to null, encodeString should fall back to the platform default charset");
    }

    @Test
    @DisplayName("UTF‑16 (big‑endian with BOM) correctly encodes an emoji surrogate pair")
    void encodeString_utf16_emojiSurrogatePair() {
        encoder.setCharset(StandardCharsets.UTF_16);
        // U+1F600
        String input = "😀";
        byte[] actual = encoder.encodeString(input);
        byte[] expected = toBytes(input, StandardCharsets.UTF_16);
        assertArrayEquals(expected, actual, "UTF‑16 encoding of an emoji should contain BOM + surrogate pair bytes");
    }

    @Test
    @DisplayName("UTF‑16LE encoding of an empty string yields an empty byte array")
    void encodeString_utf16le_emptyString() {
        encoder.setCharset(StandardCharsets.UTF_16LE);
        String input = "";
        byte[] actual = encoder.encodeString(input);
        // no BOM for UTF‑16LE
        byte[] expected = new byte[0];
        assertArrayEquals(expected, actual, "UTF‑16LE should not emit a BOM for an empty string");
    }
}