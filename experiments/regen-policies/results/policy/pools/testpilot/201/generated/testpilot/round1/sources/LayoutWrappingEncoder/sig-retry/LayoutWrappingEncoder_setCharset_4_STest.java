package ch.qos.logback.core.encoder;

import ch.qos.logback.core.LayoutBase;
import java.nio.charset.Charset;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(java.nio.charset.Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mocked layout that actually has a setCharset method
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        LayoutBase<Object> mockLayout = (LayoutBase<Object>) Mockito.mock(LayoutBase.class);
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
