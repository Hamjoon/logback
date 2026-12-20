package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EchoEncoder_headerBytes_3_SBTest {

    @Test
    public void testHeaderBytes() throws Exception {
        // Create an EchoEncoder instance
        EchoEncoder encoder = new EchoEncoder();

        // By default, fileHeader should be null, so headerBytes() must return null
        assertNull("headerBytes() should return null when fileHeader is not set", encoder.headerBytes());

        // Define a header string
        String header = "TestHeader123";

        // -----------------------------------------------------------------
        // The EchoEncoder (via EncoderBase) does not expose a public
        // setFileHeader(String) method in the version under test.
        // We therefore set the private 'fileHeader' field via reflection.
        // -----------------------------------------------------------------
        Field fileHeaderField = null;
        Class<?> cls = encoder.getClass();
        // Walk up the class hierarchy until we find the field
        while (cls != null) {
            try {
                fileHeaderField = cls.getDeclaredField("fileHeader");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Unable to locate 'fileHeader' field in EchoEncoder hierarchy", fileHeaderField);
        fileHeaderField.setAccessible(true);
        fileHeaderField.set(encoder, header);
        // -----------------------------------------------------------------

        // Retrieve the header bytes
        byte[] result = encoder.headerBytes();

        // Verify that the result is not null
        assertNotNull("headerBytes() should not return null after setting fileHeader", result);

        // Verify that the returned bytes match the expected UTF‑8 bytes of the header string
        // EchoEncoder uses String.getBytes() which uses the platform default charset;
        // for test stability we compare against the same call.
        byte[] expected = header.getBytes();
        assertArrayEquals("headerBytes() should return the exact bytes of the fileHeader string",
                expected, result);
    }
}
