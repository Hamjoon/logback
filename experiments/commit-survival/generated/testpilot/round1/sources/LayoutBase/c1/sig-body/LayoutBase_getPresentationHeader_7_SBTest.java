package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getPresentationHeader_7_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Minimal implementation – not used in this test
                return "";
            }
        };

        // 1. By default the presentation header should be null
        assertNull("Default presentation header must be null", layout.getPresentationHeader());

        // 2. After setting a non‑null header, getPresentationHeader should return the same value
        String header = "Header line 1\nHeader line 2";
        layout.setPresentationHeader(header);
        assertEquals("Presentation header should match the value set", header, layout.getPresentationHeader());

        // 3. Setting the header back to null should result in a null return value
        layout.setPresentationHeader(null);
        assertNull("Presentation header should be null after being cleared", layout.getPresentationHeader());
    }
}
