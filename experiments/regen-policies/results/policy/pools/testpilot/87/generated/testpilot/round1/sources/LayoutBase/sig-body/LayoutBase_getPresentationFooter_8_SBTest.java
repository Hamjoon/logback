package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationFooter_8_SBTest {

    @Test
    public void testGetPresentationFooter() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // By default the presentation footer should be null
        assertNull("Default presentation footer should be null", layout.getPresentationFooter());

        // Set a footer and verify it is returned correctly
        String footer = "Test Footer";
        layout.setPresentationFooter(footer);
        assertEquals("Presentation footer should match the value set", footer, layout.getPresentationFooter());

        // Reset the footer to null and verify again
        layout.setPresentationFooter(null);
        assertNull("Presentation footer should be null after resetting", layout.getPresentationFooter());
    }
}
