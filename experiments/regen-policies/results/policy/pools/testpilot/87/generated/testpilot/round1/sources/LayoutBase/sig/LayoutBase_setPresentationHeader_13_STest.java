package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationHeader_13_STest {

    @Test
    public void testSetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return null; // not relevant for this test
            }
        };

        // Initially the presentation header should be null
        assertNull("Initial presentation header should be null", layout.getPresentationHeader());

        // Set a non‑null header and verify it is stored correctly
        String header = "My Presentation Header";
        layout.setPresentationHeader(header);
        assertEquals("Presentation header should match the value set", header, layout.getPresentationHeader());

        // Set the header to null and verify it is cleared
        layout.setPresentationHeader(null);
        assertNull("Presentation header should be null after setting null", layout.getPresentationHeader());
    }
}
