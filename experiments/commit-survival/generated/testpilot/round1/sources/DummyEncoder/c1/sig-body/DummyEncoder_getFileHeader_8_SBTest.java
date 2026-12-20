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
// public String getFileHeader()
// public String getFileHeader() {
//         return fileHeader;
//     }
public class DummyEncoder_getFileHeader_8_SBTest {

    @Test
    public void testGetFileHeader() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Verify that the default file header is null
        assertNull("Default fileHeader should be null", encoder.getFileHeader());

        // Define a custom header and set it on the encoder
        String expectedHeader = "CUSTOM_HEADER";
        encoder.setFileHeader(expectedHeader);

        // Verify that getFileHeader returns the value that was set
        assertEquals("File header should match the value set via setFileHeader", expectedHeader, encoder.getFileHeader());
    }
}
