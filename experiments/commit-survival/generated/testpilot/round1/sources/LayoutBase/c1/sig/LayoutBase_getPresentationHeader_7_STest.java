package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationHeader_7_STest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Not relevant for this test
                return null;
            }
        };

        // 1. By default the presentation header should be null
        assertNull("Default presentation header must be null", layout.getPresentationHeader());

        // 2. After setting a non‑null header, the getter must return the same value
        String header = "My Presentation Header";
        layout.setPresentationHeader(header);
        assertEquals("Getter should return the header that was set", header, layout.getPresentationHeader());

        // 3. Setting the header back to null should make the getter return null again
        layout.setPresentationHeader(null);
        assertNull("Presentation header should be null after being reset", layout.getPresentationHeader());
    }
}
