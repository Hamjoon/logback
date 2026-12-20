package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_footerBytes_2_SBTest {

    @Test
    public void testFooterBytes() {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // 1. When no footer is set, footerBytes() should return null
        assertNull("footerBytes() should return null when fileFooter is not set", encoder.footerBytes());

        // 2. Set a footer and verify that footerBytes() returns the correct byte array
        String expectedFooter = "testFooter";
        encoder.setFileFooter(expectedFooter);

        byte[] actualBytes = encoder.footerBytes();
        assertNotNull("footerBytes() should not return null after setting fileFooter", actualBytes);
        assertArrayEquals("footerBytes() should return the UTF‑8 bytes of the footer string",
                expectedFooter.getBytes(), actualBytes);
    }
}
