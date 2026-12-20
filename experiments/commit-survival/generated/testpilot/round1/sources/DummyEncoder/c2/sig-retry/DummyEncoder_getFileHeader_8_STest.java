package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileHeader_8_STest {

    @Test
    public void testGetFileHeader() {
        // Arrange: create an instance of the class under test
        DummyEncoder encoder = new DummyEncoder();

        // Act: invoke the method we want to test
        String fileHeader = encoder.getFileHeader();

        // Assert: verify the default contract of getFileHeader()
        // DummyEncoder (as defined in Logback) does not initialise a file header,
        // therefore the default value should be null.
        assertNull("File header should be null by default", fileHeader);
    }
}
