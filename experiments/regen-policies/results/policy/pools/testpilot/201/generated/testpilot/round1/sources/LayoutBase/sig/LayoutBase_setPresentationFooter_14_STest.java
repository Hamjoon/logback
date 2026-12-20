package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationFooter_14_STest {

    @Test
    public void testSetPresentationFooter() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Initially the footer should be null
        assertNull("Footer should be null before being set", layout.getPresentationFooter());

        // Set a non‑null footer and verify it is stored correctly
        String footer = "My Footer";
        layout.setPresentationFooter(footer);
        assertEquals("Footer should match the value that was set", footer, layout.getPresentationFooter());

        // Set the footer to null and verify it is cleared
        layout.setPresentationFooter(null);
        assertNull("Footer should be null after being cleared", layout.getPresentationFooter());
    }
}
