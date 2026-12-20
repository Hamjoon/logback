package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileHeader_8_STest {

    @Test
    public void testGetFileHeader() {
        // Arrange: create a fresh instance of DummyEncoder
        DummyEncoder encoder = new DummyEncoder();

        // Act: retrieve the file header
        String fileHeader = encoder.getFileHeader();

        // Assert: the header should be non‑null, non‑empty and match the expected constant
        assertNotNull("File header should not be null", fileHeader);
        assertFalse("File header should not be empty", fileHeader.isEmpty());
        assertEquals("File header does not match expected value", "dummyHeader", fileHeader);
    }
}
