package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_STest {

    @Test
    public void testHeaderBytes() {
        // EchoEncoder does not define a header, so headerBytes() should return null.
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        byte[] header = encoder.headerBytes();
        assertNull("EchoEncoder.headerBytes() should return null", header);
    }
}
