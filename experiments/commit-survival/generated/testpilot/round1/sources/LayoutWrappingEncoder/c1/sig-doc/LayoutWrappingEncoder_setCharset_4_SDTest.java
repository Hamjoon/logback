package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link LayoutWrappingEncoder#setCharset(java.nio.charset.Charset)}.
 */
public class LayoutWrappingEncoder_setCharset_4_SDTest {

    @Test
    public void testSetCharset() {
        // Arrange – a mock layout that always returns the same string containing a non‑ASCII character.
        @SuppressWarnings("unchecked")
        Layout<String> layout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(any())).thenReturn("é");

        // First encoder – ISO‑8859‑1 charset.
        LayoutWrappingEncoder<String> isoEncoder = new LayoutWrappingEncoder<>();
        isoEncoder.setLayout(layout);
        Charset iso = Charset.forName("ISO-8859-1");
        isoEncoder.setCharset(iso);
        isoEncoder.start();

        // Act – encode a dummy event.
        byte[] isoBytes = isoEncoder.encode("dummy");

        // Assert – bytes must be produced using the ISO‑8859‑1 charset.
        assertArrayEquals("ISO‑8859‑1 encoding mismatch",
                "é".getBytes(iso), isoBytes);

        // Second encoder – UTF‑8 charset.
        LayoutWrappingEncoder<String> utfEncoder = new LayoutWrappingEncoder<>();
        utfEncoder.setLayout(layout);
        utfEncoder.setCharset(StandardCharsets.UTF_8);
        utfEncoder.start();

        // Act – encode the same dummy event.
        byte[] utfBytes = utfEncoder.encode("dummy");

        // Assert – bytes must be produced using UTF‑8.
        assertArrayEquals("UTF‑8 encoding mismatch",
                "é".getBytes(StandardCharsets.UTF_8), utfBytes);

        // Verify that the layout was consulted exactly twice (once per encoder).
        Mockito.verify(layout, Mockito.times(2)).doLayout(any());
    }
}
