package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class LayoutWrappingEncoder_encode_8_SBTest {

    @Test
    public void testEncode() {
        // Arrange: mock a Layout that returns a known string for a given event
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        String event = "sampleEvent";
        String formatted = "formatted sampleEvent";

        Mockito.when(mockLayout.doLayout(event)).thenReturn(formatted);

        // Create the encoder, inject the mock layout, and start it
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        // Ensure a deterministic charset (UTF‑8) for the conversion
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.start();

        // Act: encode the event
        byte[] result = encoder.encode(event);

        // Assert: the result matches the bytes of the formatted string
        assertNotNull("Encoded byte array should not be null", result);
        assertArrayEquals("Encoded bytes should match layout output",
                formatted.getBytes(StandardCharsets.UTF_8), result);

        // Verify that the layout was invoked exactly once with the correct event
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(event);
    }
}
