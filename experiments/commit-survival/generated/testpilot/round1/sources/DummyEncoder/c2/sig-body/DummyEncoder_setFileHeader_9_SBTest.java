package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DummyEncoder_setFileHeader_9_SBTest {

    @Test
    public void testSetFileHeader() throws Exception {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        String expectedHeader = "MyFileHeader";

        // Act – set a non‑null header
        encoder.setFileHeader(expectedHeader);

        // Assert – verify the private field was updated
        Field fileHeaderField = DummyEncoder.class.getDeclaredField("fileHeader");
        fileHeaderField.setAccessible(true);
        Object actualHeader = fileHeaderField.get(encoder);
        assertEquals("The fileHeader field should contain the value passed to setFileHeader",
                     expectedHeader, actualHeader);

        // Act – set a null header
        encoder.setFileHeader(null);

        // Assert – verify the field is now null
        assertNull("The fileHeader field should be null after setting a null value",
                   fileHeaderField.get(encoder));
    }
}
