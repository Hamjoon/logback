package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationHeader_13_STest {

    @Test
    public void testSetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test
                return null;
            }
        };

        // Initially the presentation header should be null
        assertNull("Initial presentation header must be null", layout.getPresentationHeader());

        // Set a non‑null header and verify it is stored correctly
        String header = "Header line 1\nHeader line 2";
        layout.setPresentationHeader(header);
        assertEquals("Presentation header should match the value set", header, layout.getPresentationHeader());

        // Setting the header to null should clear it
        layout.setPresentationHeader(null);
        assertNull("Presentation header should be null after setting null", layout.getPresentationHeader());
    }
}
