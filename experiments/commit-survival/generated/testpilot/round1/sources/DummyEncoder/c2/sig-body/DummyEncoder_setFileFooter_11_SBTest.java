package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DummyEncoder_setFileFooter_11_SBTest {

    @Test
    public void testSetFileFooter() throws Exception {
        // Arrange
        DummyEncoder encoder = new DummyEncoder();
        String expectedFooter = "TestFooter";

        // Act
        encoder.setFileFooter(expectedFooter);

        // Assert – use reflection to read the private field
        Field footerField = DummyEncoder.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        Object actualFooter = footerField.get(encoder);
        assertEquals("The fileFooter field should be set to the provided value", expectedFooter, actualFooter);

        // Additional check: setting null should result in a null field value
        encoder.setFileFooter(null);
        Object nullFooter = footerField.get(encoder);
        assertNull("The fileFooter field should be null after setting null", nullFooter);
    }
}
