package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DummyEncoder_getFileFooter_10_SBTest {

    @Test
    public void testGetFileFooter() {
        // Arrange: create a new DummyEncoder instance
        DummyEncoder encoder = new DummyEncoder();

        // Assert default state (no footer set yet)
        assertNull("File footer should be null before it is set", encoder.getFileFooter());

        // Act: set the private field 'fileFooter' via reflection
        String expectedFooter = "myFooter";
        try {
            Field footerField = DummyEncoder.class.getDeclaredField("fileFooter");
            footerField.setAccessible(true);
            footerField.set(encoder, expectedFooter);
        } catch (Exception e) {
            fail("Failed to set fileFooter via reflection: " + e.getMessage());
        }

        // Assert: getFileFooter returns the value we set
        assertEquals("getFileFooter should return the value that was set",
                     expectedFooter, encoder.getFileFooter());
    }
}
