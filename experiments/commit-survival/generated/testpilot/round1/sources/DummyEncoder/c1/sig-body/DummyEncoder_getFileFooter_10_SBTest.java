package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileFooter_10_SBTest {

    @Test
    public void testGetFileFooter() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // By default the fileFooter should be null
        assertNull("Default fileFooter should be null", encoder.getFileFooter());

        // Set a custom footer and verify that the getter returns it
        String expectedFooter = "myCustomFooter";
        encoder.setFileFooter(expectedFooter);
        assertEquals("File footer should match the value set via setFileFooter()", 
                     expectedFooter, encoder.getFileFooter());
    }
}
