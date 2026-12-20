package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_SBTest {

    @Test
    public void testHeaderBytes() {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // By default, fileHeader should be null, so headerBytes() must return null
        assertNull("headerBytes() should return null when fileHeader is not set", encoder.headerBytes());

        // Define a header string
        String header = "TestHeader123";

        // Set the fileHeader on the encoder (EncoderBase provides setFileHeader)
        encoder.setFileHeader(header);

        // Retrieve the header bytes
        byte[] result = encoder.headerBytes();

        // Verify that the result is not null
        assertNotNull("headerBytes() should not return null after setting fileHeader", result);

        // Verify that the returned bytes match the expected UTF‑8 bytes of the header string
        // EchoEncoder uses String.getBytes() which uses the platform default charset;
        // for test stability we compare against the same call.
        byte[] expected = header.getBytes();
        assertArrayEquals("headerBytes() should return the exact bytes of the fileHeader string", expected, result);
    }
}
