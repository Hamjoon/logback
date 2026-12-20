package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DummyEncoder_setFileFooter_11_SBTest {

    @Test
    public void testSetFileFooter() throws Exception {
        DummyEncoder encoder = new DummyEncoder();

        // first, set a non‑null footer and verify the internal field is updated
        String footer = "myFileFooter";
        encoder.setFileFooter(footer);

        Field fileFooterField = DummyEncoder.class.getDeclaredField("fileFooter");
        fileFooterField.setAccessible(true);
        Object storedFooter = fileFooterField.get(encoder);
        assertEquals("The fileFooter field should contain the value passed to setFileFooter",
                     footer, storedFooter);

        // second, set a null footer and verify the field becomes null
        encoder.setFileFooter(null);
        Object storedFooterAfterNull = fileFooterField.get(encoder);
        assertNull("The fileFooter field should be null after setting a null footer",
                   storedFooterAfterNull);
    }
}
