package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_encodeString_Test {

    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – the default value of {@code val}
        // is not relevant for these tests because we call {@code encodeString}
        // directly.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        encoder = null;
    }

    static Stream<Arguments> nullCharsetProvider() {
        return Stream.of(// empty string → empty byte array (platform default charset)
        Arguments.of("", new byte[0]), // ASCII string – compare with platform default conversion
        Arguments.of("Hello World", "Hello World".getBytes()));
    }

    static Stream<Arguments> asciiCharsetProvider() {
        return Stream.of(Arguments.of("Logback", StandardCharsets.US_ASCII, "Logback".getBytes(StandardCharsets.US_ASCII)), Arguments.of("1234567890", StandardCharsets.ISO_8859_1, "1234567890".getBytes(StandardCharsets.ISO_8859_1)));
    }

    static Stream<Arguments> unicodeCharsetProvider() {
        return Stream.of(// Japanese greeting + world in UTF‑8
        Arguments.of("こんにちは世界", StandardCharsets.UTF_8, "こんにちは世界".getBytes(StandardCharsets.UTF_8)), // Emoji pair in UTF‑16BE (surrogate pairs)
        Arguments.of("😊🚀", StandardCharsets.UTF_16BE, "😊🚀".getBytes(StandardCharsets.UTF_16BE)), // Café in ISO‑8859‑1 (single‑byte representation)
        Arguments.of("café", StandardCharsets.ISO_8859_1, "café".getBytes(StandardCharsets.ISO_8859_1)));
    }

    static Stream<Arguments> unmappableCharsetProvider() {
        return Stream.of(// 'ñ' cannot be represented in US‑ASCII → replacement byte 0x3F ('?')
        Arguments.of("ñ", StandardCharsets.US_ASCII, "ñ".getBytes(StandardCharsets.US_ASCII)), // Gothic letter 𐍈 not present in windows‑1252 → replacement bytes
        Arguments.of("𐍈", Charset.forName("windows-1252"), "𐍈".getBytes(Charset.forName("windows-1252"))));
    }

    static Stream<Arguments> emptyStringCharsetProvider() {
        return Stream.of(Arguments.of(StandardCharsets.UTF_8), Arguments.of(StandardCharsets.UTF_16LE));
    }

    @Test
    void encodeString_usesPlatformDefaultWhenCharsetIsNull() {
        // GIVEN
        String input = "plain‑text";
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        // platform default charset
        byte[] expected = input.getBytes();
        assertArrayEquals(expected, actual, "encodeString should use platform default charset when none is set");
    }

    @Test
    void encodeString_usesSpecifiedCharset() {
        // GIVEN
        // contains a non‑ASCII character
        String input = "café";
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        byte[] expected = input.getBytes(utf8);
        assertArrayEquals(expected, actual, "encodeString should respect the charset set via setCharset");
    }

    @Test
    void encodeString_withDifferentCharsetProducesDifferentBytes() {
        // GIVEN
        String input = "café";
        Charset utf8 = StandardCharsets.UTF_8;
        Charset iso = StandardCharsets.ISO_8859_1;
        // WHEN – UTF‑8
        encoder.setCharset(utf8);
        byte[] utf8Bytes = encoder.encodeString(input);
        // WHEN – ISO‑8859‑1
        encoder.setCharset(iso);
        byte[] isoBytes = encoder.encodeString(input);
        // THEN
        assertNotEquals(utf8Bytes.length, isoBytes.length, "Byte array lengths should differ between UTF‑8 and ISO‑8859‑1 for non‑ASCII characters");
        assertArrayEquals(input.getBytes(utf8), utf8Bytes);
        assertArrayEquals(input.getBytes(iso), isoBytes);
    }

    @ParameterizedTest(name = "[{index}] charset=null, input=''{0}''")
    @MethodSource("nullCharsetProvider")
    void encodeString_nullCharset(String input, byte[] expected) {
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        assertArrayEquals(expected, actual, () -> "Expected bytes produced by String#getBytes() for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] charset={1}, input=''{0}''")
    @MethodSource("asciiCharsetProvider")
    void encodeString_asciiCharset(String input, Charset charset, byte[] expected) {
        // GIVEN
        encoder.setCharset(charset);
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        assertArrayEquals(expected, actual, () -> String.format("Charset %s should produce expected bytes for input \"%s\"", charset.name(), input));
    }

    @ParameterizedTest(name = "[{index}] charset={1}, input=''{0}''")
    @MethodSource("unicodeCharsetProvider")
    void encodeString_unicodeCharset(String input, Charset charset, byte[] expected) {
        encoder.setCharset(charset);
        byte[] actual = encoder.encodeString(input);
        assertArrayEquals(expected, actual, () -> String.format("Unicode test failed for charset %s and input \"%s\"", charset.name(), input));
    }

    @ParameterizedTest(name = "[{index}] charset={1}, input=''{0}'' (unmappable)")
    @MethodSource("unmappableCharsetProvider")
    void encodeString_unmappableChars(String input, Charset charset, byte[] expected) {
        encoder.setCharset(charset);
        byte[] actual = encoder.encodeString(input);
        assertArrayEquals(expected, actual, () -> String.format("Unmappable test failed for charset %s and input \"%s\"", charset.name(), input));
    }

    @ParameterizedTest(name = "[{index}] charset={0}, empty string")
    @MethodSource("emptyStringCharsetProvider")
    void encodeString_emptyString(Charset charset) {
        encoder.setCharset(charset);
        byte[] actual = encoder.encodeString("");
        assertEquals(0, actual.length, () -> "Empty string should produce zero‑length array for charset " + charset.name());
    }

    @Test
    void encodeString_nullStringThrowsNPE() {
        // No charset is set – null input should behave like String#getBytes()
        assertThrows(NullPointerException.class, () -> encoder.encodeString(null), "Passing null to encodeString must throw NullPointerException");
    }
}