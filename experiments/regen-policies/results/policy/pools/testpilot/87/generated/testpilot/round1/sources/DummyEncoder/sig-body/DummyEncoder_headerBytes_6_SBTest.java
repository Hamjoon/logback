package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_SBTest {

    @Test
    public void testHeaderBytes() {
        // Arrange: create a fresh DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Act: obtain the header bytes via the method under test
        byte[] headerBytes = encoder.headerBytes();

        // Assert: the result should not be null
        assertNotNull("headerBytes() must not return null", headerBytes);

        // Assert: the returned bytes must be exactly the same as the encoder's header()
        // (header() is protected in EncoderBase, but we are in the same package, so we can call it)
        byte[] expectedHeader = encoder.header();
        assertArrayEquals("headerBytes() should delegate to header()", expectedHeader, headerBytes);
    }
}
