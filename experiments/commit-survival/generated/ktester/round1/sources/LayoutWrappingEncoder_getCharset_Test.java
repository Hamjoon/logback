package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAware;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_getCharset_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> // used where a layout is required for start()
    mockLayout;

    @Mock
    private ContextAware // used for setParent()
    mockParent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        encoder = new LayoutWrappingEncoder<>();
        // The encoder does not require any additional wiring for the getCharset() method
    }

    @Test
    void getCharset_returnsNullWhenNotSet() {
        // Given: a newly created encoder (charset not set)
        // When
        Charset result = encoder.getCharset();
        // Then
        assertNull(result, "Charset should be null when it has not been set");
    }

    @Test
    void getCharset_returnsPreviouslySetCharset() {
        // Given
        Charset expected = StandardCharsets.UTF_8;
        encoder.setCharset(expected);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertEquals(expected, actual, "Charset returned should match the one that was set");
    }

    @Test
    void getCharset_returnsCharsetAfterSet() {
        // Given
        Charset expected = StandardCharsets.UTF_8;
        encoder.setCharset(expected);
        // When
        Charset actual = encoder.getCharset();
        // Then
        assertEquals(expected, actual, "Charset returned should match the one that was set");
    }

    @Test
    void getCharset_returnsNullAfterExplicitClear() {
        // Given: charset set to a non‑null value, then cleared with null
        encoder.setCharset(StandardCharsets.UTF_8);
        // explicit clear
        encoder.setCharset(null);
        // When
        Charset result = encoder.getCharset();
        // Then
        assertNull(result, "Charset should be null after being explicitly cleared with setCharset(null)");
    }

    @Test
    void getCharset_afterStart_returnsConfiguredCharset() {
        // Given: a non‑UTF charset and a mock layout (required for start)
        Charset iso = Charset.forName("ISO-8859-1");
        encoder.setCharset(iso);
        // layout must be non‑null for start()
        encoder.setLayout(mockLayout);
        when(mockLayout.getContentType()).thenReturn("text/plain");
        // When
        encoder.start();
        // Then
        assertTrue(encoder.isStarted(), "Encoder should be started");
        assertEquals(iso, encoder.getCharset(), "Charset after start should be the one that was configured before start");
    }

    @Test
    void getCharset_afterStop_stillReturnsConfiguredCharset() {
        // Given: UTF‑16 charset, mock layout and start the encoder
        Charset utf16 = Charset.forName("UTF-16");
        encoder.setCharset(utf16);
        encoder.setLayout(mockLayout);
        when(mockLayout.getContentType()).thenReturn("text/plain");
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started before stop");
        // When
        encoder.stop();
        // Then
        assertFalse(encoder.isStarted(), "Encoder should be stopped");
        assertEquals(utf16, encoder.getCharset(), "Charset after stop should remain the same as the one set before start");
    }

    @Test
    void getCharset_multipleUpdates_lastOneWins() {
        // Given: first set UTF‑8, then US‑ASCII
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setCharset(Charset.forName("US-ASCII"));
        // When
        Charset result = encoder.getCharset();
        // Then
        assertEquals(Charset.forName("US-ASCII"), result, "The second setCharset call should overwrite the first one");
    }

    @Test
    void getCharset_unaffectedByOtherSetters() {
        // Given: charset set to UTF‑8
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);
        // When: invoke other unrelated setters
        encoder.setImmediateFlush(true);
        encoder.setLayout(mockLayout);
        encoder.setParent(mockParent);
        // Then: charset must stay unchanged
        assertEquals(utf8, encoder.getCharset(), "Charset should remain unchanged after calling other setter methods");
    }

    @Test
    void getCharset_withDefaultCharset_returnsExactInstance() {
        // Given: JVM default charset
        Charset defaultCs = Charset.defaultCharset();
        encoder.setCharset(defaultCs);
        // When
        Charset result = encoder.getCharset();
        // Then
        assertSame(defaultCs, result, "Encoder should return the exact default Charset instance that was set");
    }
}
