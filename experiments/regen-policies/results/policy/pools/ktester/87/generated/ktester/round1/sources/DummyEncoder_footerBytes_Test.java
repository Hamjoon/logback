package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DummyEncoder_footerBytes_Test {

    // the class under test (spied)
    private DummyEncoder<Object> encoder;

    class OverridingEncoder extends DummyEncoder<Object> {

        @Override
        byte[] encodeString(String s) {
            return "invoked".getBytes(StandardCharsets.UTF_8);
        }
    }

    class OverridingEncoder extends DummyEncoder<Object> {

        @Override
        byte[] encodeString(String s) {
            return "invoked".getBytes(StandardCharsets.UTF_8);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default create a fresh *real* encoder.  Tests that need a spy will replace it.
        encoder = new DummyEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the GC and makes test intent explicit.
        encoder = null;
    }

    private static Stream<Arguments> provideCharsetVariationCases() {
        // Helper to append the default line separator (CoreConstants.LINE_SEPARATOR)
        // when the test description expects it.
        String ls = CoreConstants.LINE_SEPARATOR;
        // 1. ISO‑8859‑1 – “café” + line separator
        Charset iso = StandardCharsets.ISO_8859_1;
        String footerIso = "café";
        byte[] isoBytes = (footerIso + ls).getBytes(iso);
        // 2. US‑ASCII – “café” cannot be represented, should become “caf?” + line separator
        Charset ascii = StandardCharsets.US_ASCII;
        String footerAscii = "café";
        // Java replaces unmappable characters with '?' when using getBytes(Charset)
        byte[] asciiBytes = (footerAscii + ls).getBytes(ascii);
        // 3. UTF‑16LE – Japanese string without extra line separator
        Charset utf16le = StandardCharsets.UTF_16LE;
        String footerUtf16 = "テストフッター";
        byte[] utf16leBytes = footerUtf16.getBytes(utf16le);
        return Stream.of(Arguments.of(iso, footerIso, isoBytes), Arguments.of(ascii, footerAscii, asciiBytes), Arguments.of(utf16le, footerUtf16, utf16leBytes));
    }

    @Test
    void footerBytes_returnsNullWhenFileFooterIsNull() {
        // GIVEN: a fresh encoder whose fileFooter is still null (default state)
        // WHEN
        byte[] result = encoder.footerBytes();
        // THEN
        assertNull(result, "footerBytes() should return null when fileFooter is not set");
        // ensure that encodeString was never invoked
        verify(encoder, never()).encodeString(anyString());
    }

    @Test
    void footerBytes_encodesFileFooterWhenSet() {
        // GIVEN
        String footer = "myFooter";
        byte[] expectedBytes = new byte[] { 10, 20, 30 };
        // Stub encodeString to return a known byte array for the specific footer value.
        doReturn(expectedBytes).when(encoder).encodeString(footer);
        encoder.setFileFooter(footer);
        // WHEN
        byte[] actual = encoder.footerBytes();
        // THEN
        assertArrayEquals(expectedBytes, actual, "footerBytes() should return the bytes produced by encodeString(fileFooter)");
        // Verify that encodeString was called exactly once with the correct argument.
        verify(encoder, times(1)).encodeString(footer);
    }

    @Test
    void footerBytes_encodesFileFooterWhenSet_usingSpy() {
        // Replace the real encoder with a spy so we can stub encodeString().
        encoder = spy(new DummyEncoder<>());
        String footer = "myFooter";
        byte[] expected = new byte[] { 10, 20, 30 };
        // Stub the protected encodeString method.
        doReturn(expected).when(encoder).encodeString(footer);
        encoder.setFileFooter(footer);
        // WHEN
        byte[] actual = encoder.footerBytes();
        // THEN
        assertArrayEquals(expected, actual, "footerBytes() must return the byte array produced by encodeString(fileFooter)");
        verify(encoder, times(1)).encodeString(footer);
    }

    @ParameterizedTest(name = "[{index}] charset={0}, footer=\"{1}\"")
    @MethodSource("provideCharsetVariationCases")
    void footerBytes_encodesWithVariousCharsets(Charset charset, String footer, byte[] expectedBytes) {
        // GIVEN
        encoder.setCharset(charset);
        encoder.setFileFooter(footer);
        // WHEN
        byte[] actual = encoder.footerBytes();
        // THEN
        assertArrayEquals(expectedBytes, actual, () -> "Encoded bytes do not match for charset " + charset.name());
    }

    @Test
    void footerBytes_emptyStringReturnsEmptyArray() {
        // GIVEN
        encoder.setFileFooter("");
        // WHEN
        byte[] actual = encoder.footerBytes();
        // THEN
        assertNotNull(actual, "Result should never be null for a non‑null footer");
        assertEquals(0, actual.length, "Empty footer should produce an empty byte array");
    }

    @Test
    void footerBytes_resetFooterToNullReturnsNull() {
        // GIVEN
        encoder.setFileFooter("temporary");
        // explicit reset
        encoder.setFileFooter(null);
        // WHEN
        byte[] result = encoder.footerBytes();
        // THEN
        assertNull(result, "footerBytes() must return null after footer is reset to null");
    }

    @Test
    void footerBytes_defaultCharsetAppendsLineSeparator() {
        // GIVEN
        String footer = "testFooter";
        // The default charset of EncoderBase is UTF‑8; we rely on that.
        encoder.setFileFooter(footer);
        // WHEN
        byte[] actual = encoder.footerBytes();
        // THEN
        byte[] expected = (footer + CoreConstants.LINE_SEPARATOR).getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, actual, "Default charset (UTF‑8) should encode footer + line separator");
    }

    @Test
    void footerBytes_subclassOverrideEncodeString_isHonoured() {
        // GIVEN a subclass that returns the literal bytes of the word "invoked"
        class OverridingEncoder extends DummyEncoder<Object> {

            @Override
            byte[] encodeString(String s) {
                return "invoked".getBytes(StandardCharsets.UTF_8);
            }
        }
        DummyEncoder<Object> custom = new OverridingEncoder();
        custom.setFileFooter("anything");
        // WHEN
        byte[] result = custom.footerBytes();
        // THEN
        assertArrayEquals("invoked".getBytes(StandardCharsets.UTF_8), result, "footerBytes() must return the bytes produced by the overridden encodeString");
    }

    @Test
    void footerBytes_nullCharsetThrowsNullPointerException() {
        // GIVEN
        encoder.setFileFooter("nonNull");
        // force a null charset
        encoder.setCharset(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.footerBytes(), "A null charset should cause a NullPointerException during encoding");
    }

    @Test
    void footerBytes_malformedUnicodeThrowsIllegalArgumentException() {
        // GIVEN a string with an isolated high surrogate (invalid UTF‑16)
        String malformed = "\uD800test";
        encoder.setFileFooter(malformed);
        encoder.setCharset(StandardCharsets.UTF_8);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> encoder.footerBytes(), "Malformed Unicode should cause IllegalArgumentException from encodeString");
    }
}
