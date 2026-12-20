package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationHeader_7_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // By default the presentation header should be null
        assertNull("Presentation header should be null before being set", layout.getPresentationHeader());

        // Set a presentation header and verify the getter returns the same value
        String expectedHeader = "Test Header";
        layout.setPresentationHeader(expectedHeader);
        assertEquals("Presentation header should match the value that was set",
                     expectedHeader, layout.getPresentationHeader());
    }
}
