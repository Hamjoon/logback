package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_footerBytes_2_STest {

    @Test
    public void testFooterBytes() {
        // Create an EchoEncoder instance (raw type is sufficient for this test)
        EchoEncoder encoder = new EchoEncoder();

        // The footerBytes() method is expected to return null (no footer defined)
        byte[] footer = encoder.footerBytes();

        // Verify that the returned footer is null
        assertNull("EchoEncoder.footerBytes() should return null", footer);
    }
}
