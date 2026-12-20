package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#getCharset()}.
 */
public class LayoutWrappingEncoder_getCharset_3_SBTest {

    @Test
    public void testGetCharset() {
        // Arrange: create encoder and a dummy layout (required by the encoder API)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        Layout<String> dummyLayout = Mockito.mock(Layout.class);
        encoder.setLayout(dummyLayout);

        // Act: set a known charset and retrieve it
        Charset expected = StandardCharsets.UTF_8;
        encoder.setCharset(expected);
        Charset actual = encoder.getCharset();

        // Assert: the returned charset is exactly the one that was set
        assertSame("Encoder should return the charset that was set", expected, actual);
    }
}
