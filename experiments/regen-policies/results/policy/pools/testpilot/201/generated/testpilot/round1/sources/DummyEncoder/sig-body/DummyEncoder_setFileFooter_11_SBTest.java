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

        // Act – set a non‑null footer
        encoder.setFileFooter(expectedFooter);

        // Assert – verify the private field was updated
        Field footerField = DummyEncoder.class.getDeclaredField("fileFooter");
        footerField.setAccessible(true);
        Object actualFooter = footerField.get(encoder);
        assertEquals("The fileFooter field should contain the value set via setFileFooter",
                     expectedFooter, actualFooter);

        // Act – set a null footer
        encoder.setFileFooter(null);

        // Assert – verify the field is now null
        assertNull("The fileFooter field should be null after setting a null value",
                   footerField.get(encoder));
    }
}
