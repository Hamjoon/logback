package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link LayoutWrappingEncoder#encode(Object)}.
 */
public class LayoutWrappingEncoder_encode_8_STest {

    @Test
    public void testEncode() {
        // Arrange: mock a Layout that returns a known string for a given event
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout("event")).thenReturn("hello");
        Mockito.when(mockLayout.doLayout("nullEvent")).thenReturn(null);

        // Create the encoder and wire the mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start(); // initialise internal state if needed

        // Act & Assert: normal encoding
        byte[] encoded = encoder.encode("event");
        assertArrayEquals("hello".getBytes(StandardCharsets.UTF_8), encoded);

        // Act & Assert: layout returns null → encoder should return null
        byte[] nullEncoded = encoder.encode("nullEvent");
        assertNull(nullEncoded);

        encoder.stop();
    }
}
