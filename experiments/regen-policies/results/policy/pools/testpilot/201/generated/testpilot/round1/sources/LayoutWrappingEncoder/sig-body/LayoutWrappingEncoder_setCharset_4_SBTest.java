package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_SBTest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout("msg")).thenReturn("hello");

        // Act: set layout, charset and start the encoder
        encoder.setLayout(layout);
        Charset utf16 = StandardCharsets.UTF_16;
        encoder.setCharset(utf16);
        encoder.start();

        // Assert: the charset field is correctly stored
        assertEquals("Charset should be set to UTF-16", utf16, encoder.getCharset());

        // Encode a sample event and verify the bytes are produced using the set charset
        byte[] encoded = encoder.encode("msg");
        assertNotNull("Encoded byte array must not be null", encoded);
        assertArrayEquals("Encoded bytes must match the layout output encoded with UTF-16",
                "hello".getBytes(utf16), encoded);
    }
}
