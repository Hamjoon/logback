package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_header_5_STest {

    @Test
    public void testHeader() {
        // Arrange: create the encoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Act: retrieve the header byte array
        byte[] header = encoder.header();

        // Assert: the header should be the empty byte array defined in CoreConstants
        assertNotNull("Header must not be null", header);
        assertSame("Header should be the shared empty byte array",
                CoreConstants.EMPTY_BYTE_ARRAY, header);
        // Additionally verify that its length is zero
        assertEquals("Header length should be zero", 0, header.length);
    }
}
