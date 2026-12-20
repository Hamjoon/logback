package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(java.nio.charset.Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_SBDTest {

    @Test
    public void testSetCharset() {
        // Arrange: a mock layout that returns a string containing a non‑ASCII character.
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        String message = "café";
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn(message);

        // Encoder configured with ISO‑8859‑1 charset.
        LayoutWrappingEncoder<Object> isoEncoder = new LayoutWrappingEncoder<>();
        isoEncoder.setLayout(layout);
        isoEncoder.setCharset(StandardCharsets.ISO_8859_1);
        isoEncoder.start();
        byte[] isoBytes = isoEncoder.encode(new Object());

        // Encoder configured with UTF‑8 charset.
        LayoutWrappingEncoder<Object> utfEncoder = new LayoutWrappingEncoder<>();
        utfEncoder.setLayout(layout);
        utfEncoder.setCharset(StandardCharsets.UTF_8);
        utfEncoder.start();
        byte[] utfBytes = utfEncoder.encode(new Object());

        // Assert that each encoder uses the charset that was set.
        assertArrayEquals(message.getBytes(StandardCharsets.ISO_8859_1), isoBytes);
        assertArrayEquals(message.getBytes(StandardCharsets.UTF_8), utfBytes);

        // The two byte arrays must differ because the character 'é' is encoded differently.
        assertThat(utfBytes, Matchers.not(Matchers.equalTo(isoBytes)));
    }
}
