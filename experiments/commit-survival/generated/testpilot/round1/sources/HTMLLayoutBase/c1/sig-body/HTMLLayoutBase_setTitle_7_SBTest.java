package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_SBTest {

    @Test
    public void testSetTitle() {
        // Create a minimal concrete instance of HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test
                return "";
            }
        };

        // Verify that the default title is null
        assertNull("Initial title should be null", layout.getTitle());

        // Set a non‑null title and verify it is stored correctly
        String firstTitle = "Test Title 1";
        layout.setTitle(firstTitle);
        assertEquals("Title should be set to the provided non‑null value", firstTitle, layout.getTitle());

        // Set another title to ensure the field can be overwritten
        String secondTitle = "Another Title";
        layout.setTitle(secondTitle);
        assertEquals("Title should be overwritten with the new value", secondTitle, layout.getTitle());

        // Set title to null and verify that it becomes null
        layout.setTitle(null);
        assertNull("Title should be null after setting null", layout.getTitle());
    }
}
