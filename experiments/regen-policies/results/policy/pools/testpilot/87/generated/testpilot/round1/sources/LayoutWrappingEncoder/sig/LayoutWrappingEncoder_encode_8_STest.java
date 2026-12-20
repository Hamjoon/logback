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
        // Arrange – a mock Layout that returns a known string for a given event
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout("event1")).thenReturn("formatted-event1");
        Mockito.when(mockLayout.doLayout("event2")).thenReturn(null);

        // Encoder under test
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // Act – encode a normal event
        byte[] bytes = encoder.encode("event1");

        // Assert – the bytes correspond to the layout's string in UTF‑8
        assertNotNull("Encoded bytes should not be null for a non‑null layout result", bytes);
        assertArrayEquals("Encoded bytes differ from expected UTF‑8 representation",
                "formatted-event1".getBytes(StandardCharsets.UTF_8), bytes);

        // Act – encode an event whose layout returns null
        byte[] nullBytes = encoder.encode("event2");

        // Assert – encode should return null when the layout yields null
        assertNull("Encoded bytes should be null when layout.doLayout returns null", nullBytes);
    }
}
