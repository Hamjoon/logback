package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setCharset_4_SBDTest {

    @Test
    public void testSetCharset() {
        // Arrange: a layout that always returns the same string containing a non‑ASCII character
        @SuppressWarnings("unchecked")
        Layout<String> layout = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(layout.doLayout(Mockito.anyString())).thenReturn("café");

        // Encoder using ISO‑8859‑1 charset
        LayoutWrappingEncoder<String> isoEncoder = new LayoutWrappingEncoder<>();
        isoEncoder.setLayout(layout);
        isoEncoder.setCharset(StandardCharsets.ISO_8859_1);
        isoEncoder.start();

        byte[] isoBytes = isoEncoder.encode("dummy-event");
        byte[] expectedIso = "café".getBytes(StandardCharsets.ISO_8859_1);
        assertArrayEquals("Bytes should be encoded with ISO‑8859‑1 charset", expectedIso, isoBytes);

        // Encoder using UTF‑8 charset
        LayoutWrappingEncoder<String> utfEncoder = new LayoutWrappingEncoder<>();
        utfEncoder.setLayout(layout);
        utfEncoder.setCharset(StandardCharsets.UTF_8);
        utfEncoder.start();

        byte[] utfBytes = utfEncoder.encode("dummy-event");
        byte[] expectedUtf = "café".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Bytes should be encoded with UTF‑8 charset", expectedUtf, utfBytes);

        // The two byte arrays must differ because the charset influences the encoding
        assertFalse("ISO‑8859‑1 and UTF‑8 encodings of the same string must differ",
                Arrays.equals(isoBytes, utfBytes));
    }
}
