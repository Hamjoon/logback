package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class HTMLLayoutBase_getTitle_8_SBTest {

    @Test
    public void testGetTitle() {
        // Create a minimal concrete instance of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide an empty converter map for the purposes of this test
                return new HashMap<>();
            }
        };

        // Capture the default title (could be null or empty depending on implementation)
        String defaultTitle = layout.getTitle();

        // Set a new title and verify that getTitle returns the value we set
        String expectedTitle = "Test Title";
        layout.setTitle(expectedTitle);
        assertEquals(
                "The title returned by getTitle() should match the value set via setTitle()",
                expectedTitle,
                layout.getTitle()
        );

        // Ensure that the title has actually changed from its default state
        assertNotEquals(
                "The title after setting should differ from the default value",
                defaultTitle,
                layout.getTitle()
        );
    }
}
