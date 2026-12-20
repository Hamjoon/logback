package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_SBTest {

    @Test
    public void testHeaderBytes() {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // 1. When fileHeader is null, headerBytes() must return null
        assertNull("headerBytes() should return null when fileHeader is not set",
                encoder.headerBytes());

        // 2. When fileHeader is set, headerBytes() must return its byte representation
        String header = "myHeader";
        encoder.setFileHeader(header); // EchoEncoder provides a public setter for fileHeader
        byte[] expected = header.getBytes(); // default charset, same as EchoEncoder implementation
        assertArrayEquals("headerBytes() should return the bytes of the configured fileHeader",
                expected, encoder.headerBytes());
    }
}
