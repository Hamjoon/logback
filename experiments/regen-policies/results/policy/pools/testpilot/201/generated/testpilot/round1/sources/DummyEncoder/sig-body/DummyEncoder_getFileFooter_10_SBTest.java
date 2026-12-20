package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_getFileFooter_10_SBTest {

    @Test
    public void testGetFileFooter() {
        // Create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // By default the fileFooter should be null (or empty depending on implementation)
        // Verify the default state
        assertNull("Default fileFooter should be null", encoder.getFileFooter());

        // Define a custom footer and set it on the encoder
        String expectedFooter = "CUSTOM_FOOTER";
        encoder.setFileFooter(expectedFooter);

        // Verify that getFileFooter returns the value that was set
        assertEquals("getFileFooter should return the value set via setFileFooter",
                     expectedFooter, encoder.getFileFooter());
    }
}
