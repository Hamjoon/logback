package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link LayoutWrappingEncoder#encode(Object)}.
 */
public class LayoutWrappingEncoder_encode_8_SBTest {

    @Test
    public void testEncode() {
        // Arrange: create a mock Layout that returns a known string for a given event
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        String event = "sampleEvent";
        String formatted = "formatted message";

        Mockito.when(mockLayout.doLayout(event)).thenReturn(formatted);

        // Create the encoder and inject the mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        // No need to start the encoder for the encode() method itself

        // Act: encode the event
        byte[] actualBytes = encoder.encode(event);

        // Assert: the returned byte array matches the UTF‑8 encoding of the formatted string
        byte[] expectedBytes = formatted.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Encoded bytes should match the layout's formatted string in UTF‑8",
                expectedBytes, actualBytes);
    }
}
