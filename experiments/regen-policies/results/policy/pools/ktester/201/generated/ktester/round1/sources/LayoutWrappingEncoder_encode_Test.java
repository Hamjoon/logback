package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.nio.charset.Charset;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_encode_Test {

    // -------------------------------------------------------------------------
    @Mock
    Layout<String> // mock for the Layout dependency
    layoutMock;

    // instance under test
    LayoutWrappingEncoder<String> encoder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for each test and wire the mocked layout.
        encoder = new LayoutWrappingEncoder<>();
        // The encoder expects a Layout; we provide the mock.
        encoder.setLayout(layoutMock);
        // Use a known charset so that the conversion to bytes is deterministic.
        encoder.setCharset(StandardCharsets.UTF_8);
        // The EncoderBase implementation requires start() before use.
        encoder.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(layoutMock);
        // Stop the encoder to clean up any internal state.
        encoder.stop();
    }

    @Test
    void encode_shouldReturnUtf8BytesOfLayoutOutput() {
        // GIVEN
        String event = "sample-event";
        String layoutResult = "formatted: sample-event";
        // Mock the layout to return a predictable string.
        when(layoutMock.doLayout(event)).thenReturn(layoutResult);
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        assertArrayEquals(layoutResult.getBytes(StandardCharsets.UTF_8), actualBytes, "Encoded bytes must match the UTF‑8 representation of the layout output");
        // Verify that the layout was invoked exactly once with the supplied event.
        verify(layoutMock, times(1)).doLayout(event);
    }

    @Test
    void encode_withEmptyLayoutResult_returnsEmptyByteArray() {
        // GIVEN
        String event = "any-event";
        when(layoutMock.doLayout(event)).thenReturn("");
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        assertEquals(0, actualBytes.length, "Encoding an empty string should yield an empty byte array");
        verify(layoutMock).doLayout(event);
    }

    @Test
    void encode_whenLayoutReturnsNull_behavesGracefully() {
        // GIVEN
        String event = "null-event";
        when(layoutMock.doLayout(event)).thenReturn(null);
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        // The private convertToBytes method in EncoderBase treats null as an empty string.
        // Therefore we expect an empty byte array.
        assertEquals(0, actualBytes.length, "When layout.doLayout returns null, encode should produce an empty byte array");
        verify(layoutMock).doLayout(event);
    }

    @Test
    void encode_whenLayoutIsNull_throwsNullPointerException() {
        // GIVEN
        encoder.setLayout(null);
        String event = "any";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encode(event), "Calling encode with a null layout should throw NullPointerException");
    }

    @Test
    void encode_eventIsNull_layoutHandlesIt() {
        // GIVEN
        when(layoutMock.doLayout(null)).thenReturn("nullHandled");
        // WHEN
        byte[] actualBytes = encoder.encode(null);
        // THEN
        assertArrayEquals("nullHandled".getBytes(StandardCharsets.UTF_8), actualBytes, "Encoder must correctly encode the string returned for a null event");
        verify(layoutMock).doLayout(null);
    }

    @Test
    void encode_constantLayoutResult() {
        // GIVEN
        String event = "testEvent";
        when(layoutMock.doLayout(event)).thenReturn("simpleMessage");
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        assertArrayEquals("simpleMessage".getBytes(StandardCharsets.UTF_8), actualBytes);
        verify(layoutMock).doLayout(event);
    }

    @Test
    void encode_unicodeCharacters() {
        // GIVEN
        String event = "unicodeEvent";
        // "Hello" in Japanese
        String japanese = "こんにちは";
        when(layoutMock.doLayout(event)).thenReturn(japanese);
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        assertArrayEquals(japanese.getBytes(StandardCharsets.UTF_8), actualBytes);
        verify(layoutMock).doLayout(event);
    }

    @Test
    void encode_customCharset_iso88591() {
        // GIVEN
        Charset iso = StandardCharsets.ISO_8859_1;
        encoder.setCharset(iso);
        String event = "charsetEvent";
        // contains 'é' which is representable in ISO‑8859‑1
        String text = "café";
        when(layoutMock.doLayout(event)).thenReturn(text);
        // WHEN
        byte[] actualBytes = encoder.encode(event);
        // THEN
        assertArrayEquals(text.getBytes(iso), actualBytes);
        verify(layoutMock).doLayout(event);
    }

    @Test
    void encode_layoutReturnsNull_throwsNullPointerException() {
        // GIVEN
        String event = "any";
        when(layoutMock.doLayout(event)).thenReturn(null);
        // WHEN / THEN
        // According to the specification in the provided JSON, a null layout result
        // should cause a NullPointerException. If the real implementation returns an
        // empty array, this test will fail, highlighting a discrepancy.
        assertThrows(NullPointerException.class, () -> encoder.encode(event), "When layout.doLayout returns null, encode is expected to throw NullPointerException");
    }

    @Test
    void encode_layoutThrowsIllegalArgumentException_propagates() {
        // GIVEN
        String event = "any";
        when(layoutMock.doLayout(event)).thenThrow(new IllegalArgumentException("boom"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> encoder.encode(event));
        assertEquals("boom", ex.getMessage());
        verify(layoutMock).doLayout(event);
    }

    @Test
    void encode_charsetSetToNull_throwsNullPointerException() {
        // GIVEN
        // explicit null charset
        encoder.setCharset(null);
        String event = "any";
        when(layoutMock.doLayout(event)).thenReturn("doesn't matter");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> encoder.encode(event), "A null charset should cause a NullPointerException when converting to bytes");
    }

    @Test
    void encode_encoderNotStarted_throwsIllegalStateException() {
        // GIVEN
        LayoutWrappingEncoder<String> notStartedEncoder = new LayoutWrappingEncoder<>();
        notStartedEncoder.setLayout(layoutMock);
        notStartedEncoder.setCharset(StandardCharsets.UTF_8);
        // deliberately do NOT call start()
        String event = "any";
        when(layoutMock.doLayout(event)).thenReturn("irrelevant");
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> notStartedEncoder.encode(event), "Calling encode on a non‑started encoder must throw IllegalStateException");
    }

    @ParameterizedTest(name = "[{index}] event={0} → expected={1}")
    @CsvSource({ "'event1', 'msg1'", "'event2', 'msg2'", "'event3', 'msg3'" })
    void encode_parameterisedSimpleMessages(String event, String layoutResult) {
        // GIVEN
        when(layoutMock.doLayout(event)).thenReturn(layoutResult);
        // WHEN
        byte[] actual = encoder.encode(event);
        // THEN
        assertArrayEquals(layoutResult.getBytes(StandardCharsets.UTF_8), actual);
        verify(layoutMock).doLayout(event);
    }
}
