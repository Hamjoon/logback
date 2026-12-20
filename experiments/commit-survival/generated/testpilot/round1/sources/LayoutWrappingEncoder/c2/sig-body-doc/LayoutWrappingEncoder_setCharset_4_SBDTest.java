package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_SBDTest {

    @Test
    public void testSetCharset() {
        // Arrange: create encoder and a mock layout that always returns the same string
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(mockLayout.doLayout(Mockito.anyString())).thenReturn("hello");

        encoder.setLayout(mockLayout);

        // Verify the default charset is null (system default will be used)
        assertNull("Default charset should be null", encoder.getCharset());

        // Act: set a specific charset (UTF‑16LE) and start the encoder
        Charset utf16le = StandardCharsets.UTF_16LE;
        encoder.setCharset(utf16le);
        encoder.start(); // required for EncoderBase

        // Assert: the getter reflects the charset we set
        assertThat(encoder.getCharset(), is(utf16le));

        // Encode a dummy event (the layout ignores the event content)
        byte[] encoded = encoder.encode("any event");

        // The expected bytes are the UTF‑16LE representation of "hello"
        byte[] expected = "hello".getBytes(utf16le);
        assertArrayEquals("Encoded bytes must match the bytes produced with the set charset", expected, encoded);
    }
}
