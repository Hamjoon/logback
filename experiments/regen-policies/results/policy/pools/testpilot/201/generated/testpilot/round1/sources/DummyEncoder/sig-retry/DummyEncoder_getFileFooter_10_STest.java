package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileFooter_10_STest {

    @Test
    public void testGetFileFooterReturnsNullByDefault() {
        // Arrange: create an instance of the class under test
        DummyEncoder encoder = new DummyEncoder();

        // Act: invoke the method we want to test
        String footer = encoder.getFileFooter();

        // Assert: by default DummyEncoder does not define a file footer, so it should be null
        assertNull("The file footer should be null by default", footer);
    }
}
