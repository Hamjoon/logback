package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationFooter_8_STest {

    @Test
    public void testGetPresentationFooter() {
        // LayoutBase is abstract, so we create an anonymous concrete subclass.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // By default the presentation footer should be null.
        assertNull("Default presentation footer should be null", layout.getPresentationFooter());

        // Set a custom footer and verify that the getter returns the same value.
        String expectedFooter = "=== End of Log ===";
        layout.setPresentationFooter(expectedFooter);
        assertEquals("Presentation footer should match the value set via setPresentationFooter",
                     expectedFooter, layout.getPresentationFooter());
    }
}
