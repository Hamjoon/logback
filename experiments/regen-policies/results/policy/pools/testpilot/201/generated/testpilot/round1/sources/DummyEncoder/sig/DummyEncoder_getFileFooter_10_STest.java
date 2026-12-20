// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;

// ch.qos.logback.core.testUtil.DummyEncoder
// public String getFileFooter()
import ch.qos.logback.core.testUtil.DummyEncoder;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileFooter_10_STest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create an instance of the class under test
        DummyEncoder encoder = new DummyEncoder();

        // Act: invoke the method we want to test
        String footer = encoder.getFileFooter();

        // Assert: verify the result is as expected
        assertNotNull("The file footer should not be null", footer);
        assertEquals("The file footer should be the line separator defined in CoreConstants",
                CoreConstants.LINE_SEPARATOR, footer);
    }
}
