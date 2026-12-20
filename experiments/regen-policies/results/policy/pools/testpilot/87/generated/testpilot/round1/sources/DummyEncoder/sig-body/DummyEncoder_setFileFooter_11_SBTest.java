package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DummyEncoder_setFileFooter_11_SBTest {

    @Test
    public void testSetFileFooter() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // Verify that a non‑null footer is stored correctly
        String footer = "TestFooter";
        encoder.setFileFooter(footer);

        Field fileFooterField = DummyEncoder.class.getDeclaredField("fileFooter");
        fileFooterField.setAccessible(true);
        Object storedFooter = fileFooterField.get(encoder);
        assertEquals("The fileFooter field should contain the value passed to setFileFooter",
                     footer, storedFooter);

        // Verify that a null footer clears the field
        encoder.setFileFooter(null);
        assertNull("The fileFooter field should be null after setting a null value",
                   fileFooterField.get(encoder));
    }
}
