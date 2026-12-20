package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_encodeString_Test {

    private DummyEncoder<Object> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it leaves the charset as null.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        encoder = null;
    }

    private static Stream<Arguments> provideNullCharsetCases() {
        return Stream.of(// normal ASCII string, charset == null → platform default bytes
        Arguments.of("charset null; normal ASCII string", "test", "test".getBytes(), null), // empty string, charset == null → empty byte array
        Arguments.of("charset null; empty string", "", new byte[0], null), // null argument → NullPointerException
        Arguments.of("charset null; null argument", null, null, NullPointerException.class));
    }

    private static Stream<Arguments> provideUtf8CharsetCases() {
        return Stream.of(// non‑ASCII characters, should be encoded as UTF‑8
        Arguments.of("UTF‑8 charset; string with non‑ASCII characters", "tëst", "tëst".getBytes(StandardCharsets.UTF_8)), // empty string with UTF‑8 charset
        Arguments.of("UTF‑8 charset; empty string", "", new byte[0]));
    }

    private static Stream<Arguments> provideUtf16BeCharsetCases() {
        return Stream.of(Arguments.of("UTF‑16BE charset; simple ASCII string", "AB", "AB".getBytes(StandardCharsets.UTF_16BE)));
    }

    private static Stream<Arguments> provideUnsupportedCharsetCases() {
        Charset iso88591 = Charset.forName("ISO-8859-1");
        return Stream.of(Arguments.of("ISO‑8859‑1 charset; string with characters representable in this charset", iso88591, "café", "café".getBytes(iso88591)));
    }

    @Test
    void encodeString_usesDefaultCharsetWhenCharsetIsNull() {
        // GIVEN
        String input = "sample text";
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        // default platform charset
        byte[] expected = input.getBytes();
        assertArrayEquals(expected, actual, "encodeString should use the default charset when none is set");
    }

    @Test
    void encodeString_usesSpecifiedCharsetWhenCharsetIsSet() {
        // GIVEN
        String input = "tëstÜñïçødé";
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        byte[] expected = input.getBytes(utf8);
        assertArrayEquals(expected, actual, "encodeString should honour the charset set via setCharset()");
    }

    @Test
    void encodeString_nullArgumentThrowsNullPointerException() {
        // GIVEN
        // (no additional setup)
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encodeString(null), "encodeString should throw NPE when the input string is null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideNullCharsetCases")
    void encodeString_nullCharset(String description, String input, byte[] expected, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> encoder.encodeString(input), description);
        } else {
            byte[] actual = encoder.encodeString(input);
            assertArrayEquals(expected, actual, description);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideUtf8CharsetCases")
    void encodeString_UTF8Charset(String description, String input, byte[] expected) {
        // GIVEN
        encoder.setCharset(StandardCharsets.UTF_8);
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        assertArrayEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideUtf16BeCharsetCases")
    void encodeString_UTF16BECharset(String description, String input, byte[] expected) {
        // GIVEN
        encoder.setCharset(StandardCharsets.UTF_16BE);
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        assertArrayEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideUnsupportedCharsetCases")
    void encodeString_UnsupportedCharsetSimulation(String description, Charset charset, String input, byte[] expected) {
        // GIVEN
        encoder.setCharset(charset);
        // WHEN
        byte[] actual = encoder.encodeString(input);
        // THEN
        assertArrayEquals(expected, actual, description);
    }
}
