package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setFileFooter_12_SBTest {

    @Test
    public void testSetFileFooter() {
        // Create a minimal concrete LayoutBase instance via an anonymous subclass
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test
                return null;
            }
        };

        // Verify that a non‑null footer is stored correctly
        String footer = "myFooter";
        layout.setFileFooter(footer);
        assertEquals("The fileFooter should match the value set", footer, layout.getFileFooter());

        // Verify that setting a null footer clears the stored value
        layout.setFileFooter(null);
        assertNull("The fileFooter should be null after setting null", layout.getFileFooter());
    }
}
