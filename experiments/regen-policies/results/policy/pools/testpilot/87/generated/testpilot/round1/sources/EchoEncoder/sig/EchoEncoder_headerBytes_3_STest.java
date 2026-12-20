package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_STest {

    @Test
    public void testHeaderBytes() {
        // Create an EchoEncoder instance
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // The encoder must be started before use; this also initializes the charset.
        encoder.start();

        // Invoke the method under test
        byte[] header = encoder.headerBytes();

        // EchoEncoder does not define a header, so the expected result is null.
        assertNull("EchoEncoder.headerBytes() should return null when no header is defined", header);

        // Clean up
        encoder.stop();
    }
}
