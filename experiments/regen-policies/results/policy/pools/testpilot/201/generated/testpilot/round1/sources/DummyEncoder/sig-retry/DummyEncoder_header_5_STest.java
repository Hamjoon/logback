package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_header_5_STest {

    @Test
    public void testHeader() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] header = encoder.header();

        // Assert
        assertNotNull("Header should not be null", header);
        // Expected UTF‑8 BOM (0xEF,0xBB,0xBF)
        byte[] expectedBom = new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        assertArrayEquals("Header should match UTF‑8 BOM", expectedBom, header);
    }
}
