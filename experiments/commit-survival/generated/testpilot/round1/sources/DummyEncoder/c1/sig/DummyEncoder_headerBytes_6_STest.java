package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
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
        // It must be the UTF‑8 BOM defined in CoreConstants
        assertArrayEquals("headerBytes() should return CoreConstants.BOM_UTF8",
                CoreConstants.BOM_UTF8, header);
    }
}
