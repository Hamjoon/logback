package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // Arrange: create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // EncoderBase requires start() before headerBytes() can be used safely
        encoder.start();

        // Act: obtain the header bytes
        byte[] header = encoder.headerBytes();

        // Assert: header must be non‑null and must match the UTF‑8 BOM defined in CoreConstants
        assertNotNull("headerBytes() should not return null", header);
        assertArrayEquals("headerBytes() should return the UTF‑8 BOM", CoreConstants.BOM_UTF8, header);
    }
}
