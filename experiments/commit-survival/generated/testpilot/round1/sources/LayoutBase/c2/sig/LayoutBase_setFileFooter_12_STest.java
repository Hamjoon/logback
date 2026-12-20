package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileFooter_12_STest {

    @Test
    public void testSetFileFooter() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout needed for this test
                return null;
            }
        };

        // Verify default state is null
        assertNull("Initial fileFooter should be null", layout.getFileFooter());

        // Set a non‑null footer and verify it is stored correctly
        String footer = "Test Footer";
        layout.setFileFooter(footer);
        assertEquals("File footer should match the value set", footer, layout.getFileFooter());

        // Set footer to null and verify it clears the stored value
        layout.setFileFooter(null);
        assertNull("File footer should be null after setting null", layout.getFileFooter());
    }
}
