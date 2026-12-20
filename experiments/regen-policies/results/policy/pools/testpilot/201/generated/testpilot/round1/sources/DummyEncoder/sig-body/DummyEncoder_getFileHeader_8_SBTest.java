package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileHeader_8_SBTest {

    @Test
    public void testGetFileHeader() {
        // Create a fresh encoder instance
        DummyEncoder encoder = new DummyEncoder();

        // By default the file header should be null
        assertNull("Expected fileHeader to be null before any setter call", encoder.getFileHeader());

        // Define a header string and set it
        String expectedHeader = "TestFileHeader";
        encoder.setFileHeader(expectedHeader);

        // The getter should now return the exact string that was set
        assertEquals("Getter should return the header that was set via setter",
                expectedHeader, encoder.getFileHeader());
    }
}
