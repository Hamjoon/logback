package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.charset.Charset;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_encode_Test {

    // -------------------------------------------------------------------------
    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> // mocked Layout used by the encoder
    layoutMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test and inject the mocked layout.
        encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layoutMock);
        // Use a known charset so we can predict the byte representation.
        encoder.setCharset(StandardCharsets.UTF_8);
        // The EncoderBase contract expects start() to be called before use.
        encoder.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the encoder to release any resources it may hold.
        encoder.stop();
    }

    // -------------------------------------------------------------------------
    @Test
    void encode_ShouldReturnUtf8BytesProducedByLayout() {
        // GIVEN
        String event = "sample-event";
        String layoutResult = "formatted-event";
        // Configure the mocked layout to return a known string.
        when(layoutMock.doLayout(event)).thenReturn(layoutResult);
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        // Verify that the layout was invoked exactly once with the supplied event.
        verify(layoutMock, times(1)).doLayout(event);
        // The encoder should have converted the layout string to UTF‑8 bytes.
        assertArrayEquals(layoutResult.getBytes(StandardCharsets.UTF_8), actualBytes, "Encoder should return UTF‑8 bytes of the layout's output");
    }

    @Test
    void encode_WithEmptyString_ShouldReturnEmptyByteArray() {
        // GIVEN
        String event = "any-event";
        when(layoutMock.doLayout(event)).thenReturn("");
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        verify(layoutMock).doLayout(event);
        assertArrayEquals(new byte[0], actualBytes, "Encoding an empty string should yield an empty byte array");
    }

    @Test
    void encode_WithNullLayoutResult_ShouldReturnNullByteArray() {
        // GIVEN
        String event = "null-event";
        when(layoutMock.doLayout(event)).thenReturn(null);
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        verify(layoutMock).doLayout(event);
        // The implementation of convertToBytes in EncoderBase treats null as null.
        assertNull(actualBytes, "Encoding a null layout result should return null");
    }

    @Test
    @DisplayName("encode_normalString – regular event encoded with UTF‑8")
    void encode_NormalString_Utf8() {
        // GIVEN
        String event = "TestEvent";
        // simple layout returns event.toString()
        when(layoutMock.doLayout(event)).thenReturn(event);
        // WHEN
        byte[] actual = encoder.encode(event);
        // THEN
        verify(layoutMock, times(1)).doLayout(event);
        assertArrayEquals(event.getBytes(StandardCharsets.UTF_8), actual, "Encoder should return UTF‑8 bytes of the layout's output");
    }

    @Test
    @DisplayName("encode_nullLayout – layout not set should throw NPE")
    void encode_NullLayout_ThrowsNullPointerException() {
        // GIVEN
        // explicitly clear the layout
        encoder.setLayout(null);
        String event = "something";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encode(event), "Calling encode() with a null layout must throw NullPointerException");
    }

    @Test
    @DisplayName("encode_nullEvent – layout handles null event")
    void encode_NullEvent_Utf8() {
        // GIVEN
        String layoutResult = "null-event";
        when(layoutMock.doLayout(null)).thenReturn(layoutResult);
        // WHEN
        byte[] actual = encoder.encode(null);
        // THEN
        verify(layoutMock, times(1)).doLayout(null);
        assertArrayEquals(layoutResult.getBytes(StandardCharsets.UTF_8), actual, "Encoder should correctly encode the string produced for a null event");
    }

    @Test
    @DisplayName("encode_layoutReturnsNull – layout returns null should propagate NPE")
    void encode_LayoutReturnsNull_ThrowsNullPointerException() {
        // GIVEN
        String event = "any";
        when(layoutMock.doLayout(event)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encode(event), "If layout.doLayout() returns null, encode() should throw NullPointerException");
    }

    @Test
    @DisplayName("encode_specialCharacters_UTF8 – multibyte characters")
    void encode_SpecialCharacters_Utf8() {
        // GIVEN
        String event = "éßΩ";
        when(layoutMock.doLayout(event)).thenReturn(event);
        // WHEN
        byte[] actual = encoder.encode(event);
        // THEN
        byte[] expected = new byte[] { // é
        (byte) 0xC3, // é
        (byte) 0xA9, // ß
        (byte) 0xC3, // ß
        (byte) 0x9F, (byte) 0xCE, // Ω
        (byte) 0xA9 };
        assertArrayEquals(expected, actual, "UTF‑8 encoding of \"éßΩ\" does not match the expected byte sequence");
    }

    @Test
    @DisplayName("encode_specialCharacters_ISO8859_1 – characters representable in ISO‑8859‑1")
    void encode_SpecialCharacters_Iso88591() {
        // GIVEN
        encoder.setCharset(Charset.forName("ISO-8859-1"));
        String event = "éß";
        when(layoutMock.doLayout(event)).thenReturn(event);
        // WHEN
        byte[] actual = encoder.encode(event);
        // THEN
        // é, ß in ISO‑8859‑1
        byte[] expected = new byte[] { (byte) 0xE9, (byte) 0xDF };
        assertArrayEquals(expected, actual, "ISO‑8859‑1 encoding of \"éß\" does not match the expected byte sequence");
    }

    @Test
    @DisplayName("encode_largeString – 5 KB of 'A's")
    void encode_LargeString_Utf8() {
        // GIVEN
        StringBuilder sb = new StringBuilder(5000);
        sb.append("A".repeat(5000));
        String event = sb.toString();
        when(layoutMock.doLayout(event)).thenReturn(event);
        // WHEN
        byte[] actual = encoder.encode(event);
        // THEN
        assertEquals(5000, actual.length, "Encoded byte array length should match input string length");
        for (byte b : actual) {
            assertEquals((byte) 'A', b, "Each byte should be the ASCII value of 'A' (65)");
        }
    }

    @Test
    @DisplayName("encode_layoutThrowsRuntimeException – exception propagation")
    void encode_LayoutThrowsRuntimeException_Propagates() {
        // GIVEN
        String event = "anyEvent";
        when(layoutMock.doLayout(event)).thenThrow(new IllegalArgumentException("layout failure"));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> encoder.encode(event), "Encoder must propagate unchecked exceptions thrown by the layout");
        assertEquals("layout failure", thrown.getMessage());
    }

    @Test
    @DisplayName("encode_nullCharset – charset set to null should throw NPE")
    void encode_NullCharset_ThrowsNullPointerException() {
        // GIVEN
        encoder.setCharset(null);
        String event = "sample";
        when(layoutMock.doLayout(event)).thenReturn(event);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encode(event), "Encoding with a null charset must result in NullPointerException");
    }

    @Test
    @DisplayName("encode_encoderNotStarted – calling encode before start throws IllegalStateException")
    void encode_NotStarted_ThrowsIllegalStateException() {
        // GIVEN
        // Create a fresh encoder but deliberately do NOT start it.
        LayoutWrappingEncoder<String> notStartedEncoder = new LayoutWrappingEncoder<>();
        notStartedEncoder.setLayout(layoutMock);
        notStartedEncoder.setCharset(StandardCharsets.UTF_8);
        // Ensure we stop it after the test to avoid resource leakage.
        try {
            String event = "event";
            when(layoutMock.doLayout(event)).thenReturn(event);
            // WHEN / THEN
            assertThrows(IllegalStateException.class, () -> notStartedEncoder.encode(event), "Calling encode() on a non‑started encoder should throw IllegalStateException");
        } finally {
            notStartedEncoder.stop();
        }
    }
}
