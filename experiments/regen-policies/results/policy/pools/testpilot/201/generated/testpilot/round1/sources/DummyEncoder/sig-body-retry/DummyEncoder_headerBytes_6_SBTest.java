package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() {
        // Create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // By default no header is set, so headerBytes() should return null
        assertNull("Header should be null before it is set", encoder.headerBytes());

        // Define a header and set it on the encoder using reflection
        // (EncoderBase#setHeader is protected, so we cannot call it directly)
        byte[] expectedHeader = "testHeader".getBytes(StandardCharsets.UTF_8);
        try {
            // The 'header' field is declared in EncoderBase, the superclass of DummyEncoder
            Field headerField = encoder.getClass().getSuperclass().getDeclaredField("header");
            headerField.setAccessible(true);
            headerField.set(encoder, expectedHeader);
        } catch (Exception e) {
            fail("Unable to set header via reflection: " + e);
        }

        // Retrieve the header via headerBytes()
        byte[] actualHeader = encoder.headerBytes();

        // Verify that the returned header is not null
        assertNotNull("Header should not be null after it is set", actualHeader);
        // Verify that the content matches what we set
        assertArrayEquals("Header content should match the set value", expectedHeader, actualHeader);
        // Verify that the same instance is returned (headerBytes delegates to header())
        assertSame("headerBytes should return the same array instance as header()", expectedHeader, actualHeader);
    }
}
