package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getTitle_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} required for testing.
     * All abstract methods are overridden with simple stub implementations.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String getContentMarker() {
            return "";
        }
    }

    @Test
    public void testGetTitle() {
        // Arrange: create a concrete HTMLLayoutBase instance
        HTMLLayoutBase<Object> layout = new TestHTMLLayout();

        // Act & Assert: default title should be non‑null
        assertNotNull("Default title should not be null", layout.getTitle());

        // Change the title and verify the getter returns the new value
        String newTitle = "My Custom Log Title";
        layout.setTitle(newTitle);
        assertEquals(
                "The title returned by getTitle() should match the value set via setTitle()",
                newTitle,
                layout.getTitle()
        );

        // Setting the title to null should be reflected by the getter
        layout.setTitle(null);
        assertNull("When title is set to null, getTitle() should return null", layout.getTitle());
    }
}
