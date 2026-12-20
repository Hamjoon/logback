// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;

// ch.qos.logback.core.testUtil.DummyEncoder
// public void setFileHeader(String fileHeader)
import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_setFileHeader_9_STest {

    @Test
    public void testSetFileHeader() {
        DummyEncoder encoder = new DummyEncoder();

        // Verify that a non‑null header is stored correctly
        String header = "myHeader";
        encoder.setFileHeader(header);
        assertEquals("File header should be set correctly", header, encoder.getFileHeader());

        // Verify that setting a null header results in a null value
        encoder.setFileHeader(null);
        assertNull("File header should be null after setting null", encoder.getFileHeader());
    }
}
