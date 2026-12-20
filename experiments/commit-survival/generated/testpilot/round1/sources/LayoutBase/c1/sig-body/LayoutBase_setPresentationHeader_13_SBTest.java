package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationHeader_13_SBTest {

    @Test
    public void testSetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Initially the presentation header should be null
        assertNull(layout.getPresentationHeader());

        // Set a non‑null header and verify it is stored correctly
        String header = "My Presentation Header";
        layout.setPresentationHeader(header);
        assertEquals(header, layout.getPresentationHeader());

        // Set the header to null and verify the field is cleared
        layout.setPresentationHeader(null);
        assertNull(layout.getPresentationHeader());
    }
}
