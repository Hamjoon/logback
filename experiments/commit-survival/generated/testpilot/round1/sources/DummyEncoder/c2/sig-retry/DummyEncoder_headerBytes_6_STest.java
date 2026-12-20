package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class DummyEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();

        // Act
        byte[] header = encoder.headerBytes();

        // Assert
        assertNotNull("headerBytes() should never return null", header);
        // The DummyEncoder is expected to return the shared empty byte array constant.
        assertSame("headerBytes() should return CoreConstants.EMPTY_BYTE_ARRAY",
                CoreConstants.EMPTY_BYTE_ARRAY, header);
        // Verify that the array is indeed empty.
        assertEquals("headerBytes() should be an empty array", 0, header.length);
    }
}
