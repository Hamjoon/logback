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
        Layout<String> layout = (Layout<String>) Mockito.mock(Layout.class);
        String event = "myEvent";
        String formatted = "formatted-output";
        Mockito.when(layout.doLayout(event)).thenReturn(formatted);

        // Create the encoder and wire the mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        // EncoderBase requires start() to initialise the charset (defaults to UTF‑8)
        encoder.start();

        // Act: encode the event
        byte[] result = encoder.encode(event);

        // Assert: the result matches the bytes of the formatted string using UTF‑8
        assertArrayEquals(formatted.getBytes(StandardCharsets.UTF_8), result);
        // Verify that the layout was actually invoked
        Mockito.verify(layout).doLayout(event);
    }
}
