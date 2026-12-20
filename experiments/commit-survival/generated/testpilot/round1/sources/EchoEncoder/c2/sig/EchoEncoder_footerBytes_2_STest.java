package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_footerBytes_2_STest {

    @Test
    public void testFooterBytes() {
        EchoEncoder encoder = new EchoEncoder();
        // The footerBytes method is expected to return null (no footer data).
        byte[] footer = encoder.footerBytes();
        assertNull("EchoEncoder.footerBytes() should return null", footer);
    }
}
