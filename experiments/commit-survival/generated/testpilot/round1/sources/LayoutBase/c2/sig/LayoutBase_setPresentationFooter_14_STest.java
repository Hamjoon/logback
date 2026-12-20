package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationFooter_14_STest {

    @Test
    public void testSetPresentationFooter() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Initially the footer should be null
        assertNull("Footer should be null before being set", layout.getPresentationFooter());

        // Set a footer and verify it is stored correctly
        String footer = "My Footer";
        layout.setPresentationFooter(footer);
        assertEquals("Footer should match the value that was set", footer, layout.getPresentationFooter());

        // Change the footer to a different value and verify the update
        String newFooter = "Another Footer";
        layout.setPresentationFooter(newFooter);
        assertEquals("Footer should be updated to the new value", newFooter, layout.getPresentationFooter());

        // Setting the footer to null should clear it
        layout.setPresentationFooter(null);
        assertNull("Footer should be null after being cleared", layout.getPresentationFooter());
    }
}
