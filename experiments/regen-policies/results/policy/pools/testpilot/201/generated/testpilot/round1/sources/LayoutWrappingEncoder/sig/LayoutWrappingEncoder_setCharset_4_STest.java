package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(java.nio.charset.Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mocked layout
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Act: set a specific charset
        Charset charset = Charset.forName("UTF-16");
        encoder.setCharset(charset);

        // Assert: the encoder stores the charset
        assertEquals("Encoder should return the charset that was set", charset, encoder.getCharset());

        // Verify that the layout received the same charset
        Mockito.verify(mockLayout, Mockito.times(1)).setCharset(charset);
    }
}
