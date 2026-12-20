package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationFooter_14_SBTest {

    @Test
    public void testSetPresentationFooter() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Verify that a non‑null footer is stored correctly
        String footer = "My Footer";
        layout.setPresentationFooter(footer);
        assertEquals("Footer should be set correctly", footer, layout.getPresentationFooter());

        // Verify that setting a null footer clears the stored value
        layout.setPresentationFooter(null);
        assertNull("Footer should be null after setting null", layout.getPresentationFooter());
    }
}
