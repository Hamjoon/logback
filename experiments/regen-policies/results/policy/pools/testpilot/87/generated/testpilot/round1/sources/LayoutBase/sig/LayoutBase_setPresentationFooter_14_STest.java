package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationFooter_14_STest {

    @Test
    public void testSetPresentationFooter() {
        // Create a minimal concrete LayoutBase instance via anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        String expectedFooter = "Test Footer";
        layout.setPresentationFooter(expectedFooter);

        // Verify that the footer was stored correctly
        assertEquals(expectedFooter, layout.getPresentationFooter());
    }
}
