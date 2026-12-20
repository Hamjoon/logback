package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#getCharset()}.
 */
public class LayoutWrappingEncoder_getCharset_3_STest {

    @Test
    public void testGetCharset() {
        // Create the encoder under test
        LayoutWrappingEncoder<Object> encoder = new LayoutWrappingEncoder<>();

        // 1. By default the charset should be null
        assertNull("Charset should be null before any explicit setting", encoder.getCharset());

        // 2. After setting a charset, getCharset must return the same instance
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);
        assertSame("Charset returned must be the one that was set", utf8, encoder.getCharset());

        // 3. Setting a layout must not alter the charset value
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);
        assertSame("Charset must remain unchanged after setting a layout", utf8, encoder.getCharset());
    }
}
