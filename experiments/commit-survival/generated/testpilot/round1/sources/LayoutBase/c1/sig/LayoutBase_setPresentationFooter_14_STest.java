package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationFooter_14_STest {

    @Test
    public void testSetPresentationFooter() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Verify that a non‑null footer is stored correctly
        String footer = "Test Footer";
        layout.setPresentationFooter(footer);
        assertEquals("The footer should be stored exactly as set", footer, layout.getPresentationFooter());

        // Verify that setting a null footer clears the stored value
        layout.setPresentationFooter(null);
        assertNull("The footer should be null after setting null", layout.getPresentationFooter());
    }
}
