package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutBase#getPresentationFooter()}.
 */
public class LayoutBase_getPresentationFooter_8_STest {

    /**
     * Verifies that the default footer is {@code null} and that a footer set via
     * {@link LayoutBase#setPresentationFooter(String)} is returned unchanged.
     */
    @Test
    public void testGetPresentationFooter() {
        // Create a concrete instance of the abstract LayoutBase class.
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test.
                return null;
            }
        };

        // By default the presentation footer should be null.
        assertNull("Default presentation footer should be null", layout.getPresentationFooter());

        // Set a custom footer and verify that the getter returns the same value.
        String expectedFooter = "=== End of Log ===";
        layout.setPresentationFooter(expectedFooter);
        assertEquals("Presentation footer should match the value set via setter",
                     expectedFooter, layout.getPresentationFooter());
    }
}
