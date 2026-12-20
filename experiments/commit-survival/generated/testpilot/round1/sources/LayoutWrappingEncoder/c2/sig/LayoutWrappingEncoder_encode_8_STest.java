package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#encode(Object)}.
 */
public class LayoutWrappingEncoder_encode_8_STest {

    @Test
    public void testEncode() {
        // Arrange: create a mock Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        String expectedMessage = "Hello‑Logback!";
        Mockito.when(mockLayout.doLayout(Mockito.anyString())).thenReturn(expectedMessage);

        // Create the encoder and wire the mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        // start() must be called before encode() can be used
        encoder.start();

        // Act: encode a sample event
        String sampleEvent = "sample-event";
        byte[] encoded = encoder.encode(sampleEvent);

        // Assert: the returned bytes match the expected UTF‑8 representation
        assertArrayEquals(expectedMessage.getBytes(StandardCharsets.UTF_8), encoded);

        // Verify that the layout was invoked with the exact event we passed
        Mockito.verify(mockLayout).doLayout(sampleEvent);
    }
}
