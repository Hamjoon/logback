package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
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
        // The DummyEncoder is expected to return the UTF‑8 BOM as its header.
        assertNotNull("Header should not be null", header);
        // Use an explicit byte array for the UTF‑8 BOM to avoid reliance on a missing constant.
        byte[] expectedBom = new byte[] {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        assertArrayEquals("Header should match the UTF‑8 BOM defined in CoreConstants",
                expectedBom, header);
    }
}
