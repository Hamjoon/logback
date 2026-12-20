package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationFooter_8_SBTest {

    @Test
    public void testGetPresentationFooter() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous subclass
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // By default the presentation footer should be null
        assertNull("Default presentation footer should be null", layout.getPresentationFooter());

        // Set a custom footer and verify the getter returns the same value
        String expectedFooter = "Test Footer";
        layout.setPresentationFooter(expectedFooter);
        assertEquals("Getter should return the footer that was set", expectedFooter, layout.getPresentationFooter());
    }
}
