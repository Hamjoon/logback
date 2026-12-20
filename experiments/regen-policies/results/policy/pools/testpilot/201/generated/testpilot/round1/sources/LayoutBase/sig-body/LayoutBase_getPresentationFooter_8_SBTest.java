package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationFooter_8_SBTest {

    // Simple concrete subclass of LayoutBase to allow instantiation.
    private static class TestLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }
    }

    @Test
    public void testGetPresentationFooter() {
        TestLayout layout = new TestLayout();

        // By default the presentation footer should be null.
        assertNull("Default presentation footer should be null", layout.getPresentationFooter());

        // Set a non‑null footer and verify it is returned.
        String footer = "My Footer";
        layout.setPresentationFooter(footer);
        assertEquals("Presentation footer should match the value set", footer, layout.getPresentationFooter());

        // Change the footer to an empty string and verify.
        String emptyFooter = "";
        layout.setPresentationFooter(emptyFooter);
        assertEquals("Presentation footer should reflect the updated empty string", emptyFooter, layout.getPresentationFooter());

        // Finally, set it back to null and verify again.
        layout.setPresentationFooter(null);
        assertNull("Presentation footer should be null after being set to null", layout.getPresentationFooter());
    }
}
