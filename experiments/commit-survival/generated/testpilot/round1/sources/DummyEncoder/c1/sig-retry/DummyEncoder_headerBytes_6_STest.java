package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] header = encoder.headerBytes();

        // Assert
        // The header should never be null
        assertNotNull("headerBytes() should return a non‑null byte array", header);
        // It must be the UTF‑8 BOM (0xEF,0xBB,0xBF)
        byte[] expectedBom = new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        assertArrayEquals("headerBytes() should return the UTF‑8 BOM", expectedBom, header);
    }
}
