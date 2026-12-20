package ch.qos.logback.core.html;

import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SBDTest {

    @Test
    public void testGetTitle() {
        // Create a minimal concrete instance of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test.
                return "";
            }

            // HTMLLayoutBase is abstract and requires this method.
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test does not depend on any converters.
                return Collections.emptyMap();
            }
        };

        // Capture the default title (could be null, empty or a constant).
        String defaultTitle = layout.getTitle();

        // Set a new title and verify that the getter returns the same value.
        String expectedTitle = "My Test Title";
        layout.setTitle(expectedTitle);
        assertEquals(
                "The title returned by getTitle() should match the value set via setTitle().",
                expectedTitle,
                layout.getTitle()
        );

        // If the default title was non‑null, ensure the new title is different.
        if (defaultTitle != null) {
            assertNotEquals(
                    "The new title should differ from the default title.",
                    defaultTitle,
                    layout.getTitle()
            );
        }
    }
}
