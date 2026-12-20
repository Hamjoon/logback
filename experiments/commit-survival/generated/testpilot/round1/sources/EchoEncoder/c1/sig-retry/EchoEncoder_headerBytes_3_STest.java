package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_STest {

    @Test
    public void testHeaderBytes() {
        // EchoEncoder is generic; we can use any type, e.g., String
        EchoEncoder<String> encoder = new EchoEncoder<>();

        // Invoke the method under test
        byte[] header = encoder.headerBytes();

        // Verify that the header is the UTF‑8 BOM defined in CoreConstants
        assertNotNull("headerBytes() should not return null", header);
        // CoreConstants defines the UTF‑8 BOM as UTF8_BOM (byte[])
        assertArrayEquals("headerBytes() should return CoreConstants.UTF8_BOM",
                CoreConstants.UTF8_BOM, header);
    }
}
