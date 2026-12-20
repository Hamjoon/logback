package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_STest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mock layout that actually has a setCharset method
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        @SuppressWarnings("unchecked")
        LayoutBase<String> mockLayout = (LayoutBase<String>) Mockito.mock(LayoutBase.class);
        encoder.setLayout(mockLayout);

        Charset testCharset = Charset.forName("UTF-16");

        // Act: set the charset on the encoder
        encoder.setCharset(testCharset);

        // Assert: the encoder's charset field is updated
        assertEquals("Encoder should return the charset that was set", testCharset, encoder.getCharset());

        // Verify that the charset is propagated to the layout
        Mockito.verify(mockLayout).setCharset(testCharset);
    }
}
