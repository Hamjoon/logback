package ch.qos.logback.core.encoder;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class LayoutWrappingEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // ----- Scenario 1: layout provides a non‑null header -----
        @SuppressWarnings("unchecked")
        LayoutBase<Object> layoutWithHeader = Mockito.mock(LayoutBase.class);
        LayoutWrappingEncoder<Object> encoderWithHeader = new LayoutWrappingEncoder<>();
        encoderWithHeader.setLayout(layoutWithHeader);
        encoderWithHeader.setCharset(StandardCharsets.UTF_8);
        Mockito.when(layoutWithHeader.getHeader()).thenReturn("HEADER");

        byte[] headerBytes = encoderWithHeader.headerBytes();

        assertNotNull("Header bytes should not be null when layout returns a header", headerBytes);
        assertArrayEquals("Header bytes content mismatch",
                "HEADER".getBytes(StandardCharsets.UTF_8), headerBytes);

        // ----- Scenario 2: layout returns null header -----
        @SuppressWarnings("unchecked")
        LayoutBase<Object> layoutWithoutHeader = Mockito.mock(LayoutBase.class);
        LayoutWrappingEncoder<Object> encoderWithoutHeader = new LayoutWrappingEncoder<>();
        encoderWithoutHeader.setLayout(layoutWithoutHeader);
        encoderWithoutHeader.setCharset(StandardCharsets.UTF_8);
        Mockito.when(layoutWithoutHeader.getHeader()).thenReturn(null);

        assertNull("Header bytes should be null when layout returns null header",
                encoderWithoutHeader.headerBytes());
    }
}
