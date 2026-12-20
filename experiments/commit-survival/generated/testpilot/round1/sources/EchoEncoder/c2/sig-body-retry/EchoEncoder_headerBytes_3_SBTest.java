package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_SBTest {

    @Test
    public void testHeaderBytes() {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // 1. When fileHeader is null, headerBytes() should return null
        assertNull("headerBytes() must return null when fileHeader is not set",
                encoder.headerBytes());

        // 2. When fileHeader is set, headerBytes() should return its byte representation
        String header = "TestHeader";
        // EchoEncoder (via EncoderBase) provides a setter that accepts a byte array.
        encoder.setFileHeader(header.getBytes());

        byte[] expected = header.getBytes(); // default charset, same as implementation
        byte[] actual = encoder.headerBytes();

        assertArrayEquals("headerBytes() must return the bytes of the configured fileHeader",
                expected, actual);
    }
}
