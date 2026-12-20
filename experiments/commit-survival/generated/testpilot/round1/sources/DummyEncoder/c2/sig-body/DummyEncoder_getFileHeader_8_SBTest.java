package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileHeader_8_SBTest {

    @Test
    public void testGetFileHeader() {
        // Arrange: create a DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Assert: the default file header should be null
        assertNull("Default file header should be null", encoder.getFileHeader());

        // Act: set a custom file header
        String expectedHeader = "MyCustomHeader";
        encoder.setFileHeader(expectedHeader);

        // Assert: getFileHeader should return the value that was set
        assertEquals("getFileHeader should return the value set via setFileHeader",
                     expectedHeader, encoder.getFileHeader());
    }
}
