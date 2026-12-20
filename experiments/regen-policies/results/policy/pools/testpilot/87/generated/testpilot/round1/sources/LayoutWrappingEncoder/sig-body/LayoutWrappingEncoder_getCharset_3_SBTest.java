package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_getCharset_3_SBTest {

    @Test
    public void testGetCharset() {
        // Create encoder instance
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Provide a mock Layout (required for encoder initialization)
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Verify the default charset is UTF-8 as defined by CoreConstants
        Charset expectedDefault = Charset.forName(CoreConstants.UTF_8);
        assertEquals("Default charset should be UTF-8", expectedDefault, encoder.getCharset());

        // Change the charset and verify the getter reflects the new value
        Charset newCharset = Charset.forName("ISO-8859-1");
        encoder.setCharset(newCharset);
        assertEquals("Charset should be updated to ISO-8859-1", newCharset, encoder.getCharset());
    }
}
