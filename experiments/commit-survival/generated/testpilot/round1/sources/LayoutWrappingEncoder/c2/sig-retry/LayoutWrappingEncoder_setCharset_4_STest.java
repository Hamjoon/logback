package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.CharsetAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import org.mockito.Mockito;
import org.mockito.MockSettings;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mock layout that also implements CharsetAware
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // Create a mock that implements both Layout and CharsetAware
        MockSettings settings = Mockito.withSettings()
                .extraInterfaces(CharsetAware.class);
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class, settings);
        encoder.setLayout(mockLayout);

        // Act: set a specific charset
        Charset charset = Charset.forName("UTF-16");
        encoder.setCharset(charset);

        // Assert: the encoder reports the charset
        assertEquals("Encoder should return the charset that was set", charset, encoder.getCharset());

        // Verify that the charset was propagated to the layout via CharsetAware
        CharsetAware charsetAware = (CharsetAware) mockLayout;
        Mockito.verify(charsetAware).setCharset(charset);
    }
}
