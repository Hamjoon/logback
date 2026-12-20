package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_getCharset_3_SBTest {

    @Test
    public void testGetCharset() {
        // Create a LayoutWrappingEncoder instance (generic type can be any Object, use String here)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Provide a mock Layout to satisfy any internal checks (not strictly needed for charset)
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // 1. Verify the default charset is null before any explicit configuration
        assertNull("Default charset should be null", encoder.getCharset());

        // 2. Set a specific charset and verify that getCharset returns the same instance
        Charset utf8 = Charset.forName("UTF-8");
        encoder.setCharset(utf8);
        assertEquals("Charset after setting should be UTF-8", utf8, encoder.getCharset());
    }
}
