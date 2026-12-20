package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link LayoutWrappingEncoder#encode(Object)}.
 */
public class LayoutWrappingEncoder_encode_8_SBTest {

    @Test
    public void testEncode() {
        // Arrange: mock a Layout that returns a known string for a given event
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        String event = "sample-event";
        String formatted = "formatted-output\n";
        Mockito.when(mockLayout.doLayout(event)).thenReturn(formatted);

        // Create the encoder and inject the mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);
        // Ensure the encoder uses UTF‑8 (the default charset in Logback)
        encoder.setCharset(StandardCharsets.UTF_8);

        // Act: encode the event
        byte[] result = encoder.encode(event);

        // Assert: the layout was invoked and the bytes correspond to the formatted string
        Mockito.verify(mockLayout, Mockito.times(1)).doLayout(event);
        assertNotNull("Encoded result should not be null", result);
        assertArrayEquals("Encoded bytes must match the layout output in UTF‑8",
                formatted.getBytes(StandardCharsets.UTF_8), result);
    }
}
