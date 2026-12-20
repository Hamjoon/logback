package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() {
        // Create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // By default no header is set, so headerBytes() should return null
        assertNull("Header should be null before it is set", encoder.headerBytes());

        // Define a header and set it on the encoder
        byte[] expectedHeader = "testHeader".getBytes(CoreConstants.UTF_8);
        encoder.setHeader(expectedHeader);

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
