package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_SBTest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mock layout that returns a known string.
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.anyString())).thenReturn("logback-test");

        encoder.setLayout(mockLayout);

        // Act: set a specific charset.
        Charset utf8 = StandardCharsets.UTF_8;
        encoder.setCharset(utf8);

        // Assert: the charset field is updated.
        assertEquals("Charset should be set to UTF‑8", utf8, encoder.getCharset());

        // Additional behaviour check: encoding must use the supplied charset.
        encoder.start(); // start the encoder (required before encode)
        byte[] encoded = encoder.encode("any-event");
        assertArrayEquals("Encoded bytes must match layout output encoded with UTF‑8",
                "logback-test".getBytes(utf8), encoded);
    }
}
