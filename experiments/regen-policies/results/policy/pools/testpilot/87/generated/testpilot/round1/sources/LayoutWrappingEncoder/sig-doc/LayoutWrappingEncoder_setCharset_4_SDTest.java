package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LayoutWrappingEncoder_setCharset_4_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = mock(Layout.class);
        encoder.setLayout(mockLayout);

        Charset utf8 = StandardCharsets.UTF_8;

        // Act: set the charset on the encoder
        encoder.setCharset(utf8);

        // Assert: the encoder's charset field is updated
        assertEquals("Encoder charset should be the one that was set", utf8, encoder.getCharset());

        // Verify that the layout received the same charset
        verify(mockLayout, times(1)).setCharset(utf8);
    }
}
