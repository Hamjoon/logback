package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(java.nio.charset.Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        Charset utf8 = Charset.forName("UTF-8");

        // Act: set the charset on the encoder
        encoder.setCharset(utf8);

        // Assert: the encoder's charset field is updated
        assertEquals("Encoder charset should be the one that was set", utf8, encoder.getCharset());

        // Verify that the layout received the same charset
        Mockito.verify(mockLayout, Mockito.times(1)).setCharset(utf8);
    }
}
