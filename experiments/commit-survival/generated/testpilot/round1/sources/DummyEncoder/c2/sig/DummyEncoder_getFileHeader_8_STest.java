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

        // Assert: verify the contract of getFileHeader()
        // According to DummyEncoder's implementation the header should be the
        // platform line separator defined in CoreConstants.
        assertNotNull("File header should not be null", fileHeader);
        assertEquals("File header should match CoreConstants.LINE_SEPARATOR",
                CoreConstants.LINE_SEPARATOR, fileHeader);
    }
}
