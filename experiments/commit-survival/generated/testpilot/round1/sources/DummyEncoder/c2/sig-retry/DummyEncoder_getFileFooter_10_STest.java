package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileFooter_10_STest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create an instance of DummyEncoder and set a footer
        DummyEncoder encoder = new DummyEncoder();
        encoder.setFileFooter(CoreConstants.LINE_SEPARATOR);

        // Act: retrieve the file footer
        String fileFooter = encoder.getFileFooter();

        // Assert: the footer should be the line separator defined in CoreConstants
        assertNotNull("File footer should not be null", fileFooter);
        assertEquals("File footer should match CoreConstants.LINE_SEPARATOR",
                CoreConstants.LINE_SEPARATOR, fileFooter);
    }
}
