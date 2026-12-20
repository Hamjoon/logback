package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_getCharset_3_STest {

    @Test
    public void testGetCharset() {
        // Arrange: create encoder and a dummy layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Act & Assert: before any charset is set, getCharset should return null
        assertNull("Charset should be null before it is set", encoder.getCharset());

        // Act: set a specific charset
        Charset expected = StandardCharsets.ISO_8859_1;
        encoder.setCharset(expected);

        // Assert: getCharset should now return the charset that was set
        assertEquals("Charset returned by getCharset() must match the one set via setCharset()", expected, encoder.getCharset());
    }
}
