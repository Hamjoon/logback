package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_setPresentationHeader_13_STest {

    @Test
    public void testSetPresentationHeader() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Minimal implementation for testing purposes
                return null;
            }
        };

        // Verify that a non‑null header is stored correctly
        String header = "My Presentation Header";
        layout.setPresentationHeader(header);
        assertEquals("The presentation header should match the value set", header,
                layout.getPresentationHeader());

        // Verify that setting a null header clears the stored value
        layout.setPresentationHeader(null);
        assertNull("The presentation header should be null after setting null", 
                layout.getPresentationHeader());
    }
}
