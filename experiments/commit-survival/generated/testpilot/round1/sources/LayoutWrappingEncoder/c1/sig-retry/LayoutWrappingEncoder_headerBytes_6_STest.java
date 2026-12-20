package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // ----- Scenario 1: layout provides a non‑null file header -----
        Layout<String> layoutWithHeader = Mockito.mock(Layout.class);
        Mockito.when(layoutWithHeader.getFileHeader()).thenReturn("HEADER");

        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(layoutWithHeader);
        encoder.setCharset(StandardCharsets.UTF_8);

        byte[] headerBytes = encoder.headerBytes();

        assertNotNull("headerBytes should not be null when layout provides a header", headerBytes);
        assertArrayEquals(
                "headerBytes should match the UTF‑8 encoding of the header string",
                "HEADER".getBytes(StandardCharsets.UTF_8),
                headerBytes
        );

        // ----- Scenario 2: layout returns null file header -----
        Layout<String> layoutWithoutHeader = Mockito.mock(Layout.class);
        Mockito.when(layoutWithoutHeader.getFileHeader()).thenReturn(null);

        encoder.setLayout(layoutWithoutHeader);
        byte[] nullHeaderBytes = encoder.headerBytes();

        assertNull("headerBytes should be null when layout returns null header", nullHeaderBytes);
    }
}
