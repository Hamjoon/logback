package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileFooter_12_SBTest {

    @Test
    public void testSetFileFooter() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }
        };

        // Verify default state (should be null)
        assertNull("Initial fileFooter should be null", layout.getFileFooter());

        // Set a non‑null footer and verify it is stored correctly
        String footer = "MyFileFooter";
        layout.setFileFooter(footer);
        assertEquals("fileFooter should be set to the provided value", footer, layout.getFileFooter());

        // Set footer to null and verify the field is cleared
        layout.setFileFooter(null);
        assertNull("fileFooter should be null after setting null", layout.getFileFooter());
    }
}
