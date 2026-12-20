package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationHeader_13_SBTest {

    @Test
    public void testSetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase via an anonymous subclass
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // Verify default state (should be null)
        assertNull("Presentation header should be null before setting", layout.getPresentationHeader());

        // Set a non‑null header and verify it is stored correctly
        String header = "Test Header";
        layout.setPresentationHeader(header);
        assertEquals("Presentation header should match the value set", header, layout.getPresentationHeader());

        // Set a null header and verify the field is cleared
        layout.setPresentationHeader(null);
        assertNull("Presentation header should be null after setting null", layout.getPresentationHeader());
    }
}
