package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileFooter_10_SBTest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create a DummyEncoder and set a known footer value
        DummyEncoder encoder = new DummyEncoder();
        String expectedFooter = "TestFooter123";
        encoder.setFileFooter(expectedFooter);

        // Act: retrieve the footer via the getter
        String actualFooter = encoder.getFileFooter();

        // Assert: the retrieved footer matches the one that was set
        assertEquals("The file footer returned by getFileFooter() should match the value set via setFileFooter()", 
                     expectedFooter, actualFooter);
    }
}
