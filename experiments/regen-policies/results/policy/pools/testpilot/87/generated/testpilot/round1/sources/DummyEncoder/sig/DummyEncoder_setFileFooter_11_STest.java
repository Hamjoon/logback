package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_setFileFooter_11_STest {

    @Test
    public void testSetFileFooter() {
        DummyEncoder encoder = new DummyEncoder();

        // first, set a non‑null footer and verify the internal state
        String footer = "myFooter";
        encoder.setFileFooter(footer);
        try {
            java.lang.reflect.Field field = DummyEncoder.class.getDeclaredField("fileFooter");
            field.setAccessible(true);
            Object value = field.get(encoder);
            assertEquals("The fileFooter field should contain the value passed to setFileFooter()", footer, value);
        } catch (Exception e) {
            fail("Reflection on fileFooter field failed: " + e);
        }

        // then, set a null footer and verify that the field is cleared
        encoder.setFileFooter(null);
        try {
            java.lang.reflect.Field field = DummyEncoder.class.getDeclaredField("fileFooter");
            field.setAccessible(true);
            Object value = field.get(encoder);
            assertNull("The fileFooter field should be null after setting a null footer", value);
        } catch (Exception e) {
            fail("Reflection on fileFooter field failed: " + e);
        }
    }
}
