// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.EncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.testUtil.DummyEncoder
// public byte[] headerBytes()
public class DummyEncoder_headerBytes_6_STest {

    @Test
    public void testHeaderBytes() {
        // Arrange: create an instance of DummyEncoder
        DummyEncoder encoder = new DummyEncoder();

        // Act: retrieve the header bytes
        byte[] header = encoder.headerBytes();

        // Assert: header should not be null
        assertNotNull("headerBytes() must not return null", header);
        // Assert: header should be empty (length 0)
        assertEquals("headerBytes() should return an empty array", 0, header.length);
        // Assert: header should be the shared empty array constant from CoreConstants
        assertSame("headerBytes() should return CoreConstants.BYTE_ARRAY_EMPTY",
                CoreConstants.BYTE_ARRAY_EMPTY, header);
    }
}
