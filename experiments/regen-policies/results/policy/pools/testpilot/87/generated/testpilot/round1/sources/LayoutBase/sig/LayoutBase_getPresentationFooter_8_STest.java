package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationFooter_8_STest {

    // Minimal concrete implementation of LayoutBase to allow instantiation.
    private static class DummyLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No real formatting needed for this test.
            return "";
        }
    }

    @Test
    public void testGetPresentationFooter() {
        DummyLayout layout = new DummyLayout();

        // By default the presentation footer should be null.
        assertNull("Default presentation footer must be null", layout.getPresentationFooter());

        // Set a non‑null footer and verify it is returned correctly.
        String footer = "Test Footer";
        layout.setPresentationFooter(footer);
        assertEquals("Presentation footer should match the value set", footer, layout.getPresentationFooter());

        // Setting the footer to null should reset it to null.
        layout.setPresentationFooter(null);
        assertNull("Presentation footer should be null after setting null", layout.getPresentationFooter());
    }
}
