package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.EchoEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_SBTest {

    @Test
    public void testHeaderBytes() {
        EchoEncoder encoder = new EchoEncoder();

        // When fileHeader is null, headerBytes should return null
        assertNull("headerBytes should return null when fileHeader is not set", encoder.headerBytes());

        // Set a non‑null fileHeader and verify the returned bytes match the string's bytes
        String header = "TestHeader";
        encoder.setFileHeader(header.getBytes());   // use the byte[] overload
        byte[] expected = header.getBytes();
        assertArrayEquals("headerBytes should return the bytes of the fileHeader string", expected, encoder.headerBytes());
    }
}
