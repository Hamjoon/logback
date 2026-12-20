package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationFooter_8_STest {

    @Test
    public void testGetPresentationFooter() {
        // Create a minimal concrete LayoutBase instance
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No real formatting needed for this test
                return "";
            }
        };

        // By default the presentation footer should be null
        assertNull("Default presentation footer must be null", layout.getPresentationFooter());

        // Set a custom footer and verify the getter returns the same value
        String expectedFooter = "=== End of Log ===";
        layout.setPresentationFooter(expectedFooter);
        assertEquals("Presentation footer should match the value set via setter",
                     expectedFooter, layout.getPresentationFooter());
    }
}
