package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DummyEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class DummyEncoder_setFileFooter_11_STest {

    @Test
    public void testSetFileFooter() {
        DummyEncoder encoder = new DummyEncoder();

        // Verify that a non‑null footer is stored correctly
        String footer = "myFooter";
        encoder.setFileFooter(footer);
        assertEquals("The file footer should be the value that was set", footer, encoder.getFileFooter());

        // Verify that setting a null footer clears the stored value
        encoder.setFileFooter(null);
        assertNull("The file footer should be null after setting null", encoder.getFileFooter());
    }
}
