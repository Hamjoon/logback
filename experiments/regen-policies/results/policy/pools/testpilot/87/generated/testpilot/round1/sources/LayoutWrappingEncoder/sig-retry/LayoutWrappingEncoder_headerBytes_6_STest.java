package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // ----- Scenario 1: layout provides a non‑null file header -----
        @SuppressWarnings("unchecked")
        Layout<String> layoutWithHeader = (Layout<String>) Mockito.mock(Layout.class);
        // Layout does not have getHeader(); the correct method is getFileHeader()
        Mockito.when(layoutWithHeader.getFileHeader()).thenReturn("HEADER");

        LayoutWrappingEncoder<String> encoderWithHeader = new LayoutWrappingEncoder<>();
        encoderWithHeader.setLayout(layoutWithHeader);
        // start() validates the layout and prepares the encoder
        encoderWithHeader.start();

        byte[] headerBytes = encoderWithHeader.headerBytes();
        assertNotNull("Header bytes should not be null when layout supplies a header", headerBytes);
        assertArrayEquals("HEADER".getBytes(StandardCharsets.UTF_8), headerBytes);

        // ----- Scenario 2: layout returns null for file header -----
        @SuppressWarnings("unchecked")
        Layout<String> layoutWithoutHeader = (Layout<String>) Mockito.mock(Layout.class);
        Mockito.when(layoutWithoutHeader.getFileHeader()).thenReturn(null);

        LayoutWrappingEncoder<String> encoderWithoutHeader = new LayoutWrappingEncoder<>();
        encoderWithoutHeader.setLayout(layoutWithoutHeader);
        encoderWithoutHeader.start();

        assertNull("Header bytes should be null when layout file header is null",
                encoderWithoutHeader.headerBytes());
    }
}
