package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: mock a Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.anyString())).thenReturn("logback-test");

        // Create the encoder and configure it
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // Use a specific charset (UTF‑8) and set it via the method under test
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);

        // The encoder must be started before it can encode events
        encoder.start();

        // Act: encode a dummy event
        byte[] encoded = encoder.encode("dummy-event");

        // Assert: the output bytes must be the layout string encoded with UTF‑8
        assertNotNull("Encoded byte array should not be null", encoded);
        assertArrayEquals("Encoded bytes should match the layout string encoded with UTF‑8",
                "logback-test".getBytes(utf8), encoded);
    }
}
