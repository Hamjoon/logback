package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#setTitle(String)}.
 */
public class HTMLLayoutBase_setTitle_7_SBDTest {

    /**
     * Concrete subclass of {@link HTMLLayoutBase} exposing the abstract
     * {@code getDefaultConverterMap()} method with a minimal implementation.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public void start() {
            // No‑op for the purpose of this test.
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // For testing we can safely return an empty map.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetTitle() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Verify the default title defined by HTMLLayoutBase.
        assertEquals("Logback Log Messages", layout.getTitle());

        // Change the title and verify the new value is stored.
        String newTitle = "My Custom HTML Log Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());

        // Setting the title to {@code null} should result in a {@code null} value.
        layout.setTitle(null);
        assertNull(layout.getTitle());
    }
}
