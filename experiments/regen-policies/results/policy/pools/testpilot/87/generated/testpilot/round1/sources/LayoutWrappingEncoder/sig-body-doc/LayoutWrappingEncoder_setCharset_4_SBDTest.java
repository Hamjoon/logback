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
public class LayoutWrappingEncoder_setCharset_4_SBDTest {

    @Test
    public void testSetCharset() {
        // Arrange: mock a Layout that returns a known string
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.anyString())).thenReturn("encoded‑message");

        // Create the encoder and configure it
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layout);
        encoder.setCharset(StandardCharsets.UTF_16); // the charset we want to test
        encoder.start(); // required before encoding

        // Act: encode a dummy event
        byte[] encodedBytes = encoder.encode("dummy-event");

        // Assert: the encoder should have used the charset we set
        String decoded = new String(encodedBytes, StandardCharsets.UTF_16);
        assertEquals("encoded‑message", decoded);

        // Also verify that the getter reflects the charset we set
        Charset actualCharset = encoder.getCharset();
        assertEquals(StandardCharsets.UTF_16, actualCharset);
    }
}
