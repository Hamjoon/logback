package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_SBTest {

    @Test
    public void testHeaderBytes() throws Exception {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // 1. When fileHeader is null, headerBytes() must return null
        assertNull("headerBytes() should return null when fileHeader is not set",
                encoder.headerBytes());

        // 2. When fileHeader is set, headerBytes() must return its byte representation
        String header = "myHeader";

        // EchoEncoder does not expose a public setter for fileHeader, so set it via reflection
        Field fileHeaderField = EchoEncoder.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        fileHeaderField.set(encoder, header);

        byte[] expected = header.getBytes(); // default charset, same as EchoEncoder implementation
        assertArrayEquals("headerBytes() should return the bytes of the configured fileHeader",
                expected, encoder.headerBytes());
    }
}
