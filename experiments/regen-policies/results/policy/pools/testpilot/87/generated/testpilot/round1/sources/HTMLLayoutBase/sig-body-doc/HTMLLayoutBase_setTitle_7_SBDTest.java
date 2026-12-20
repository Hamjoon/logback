package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_setTitle_7_SBDTest {

    /**
     * Concrete subclass of {@link HTMLLayoutBase} exposing the protected {@code title}
     * field via a getter so that we can verify the effect of {@code setTitle(String)}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public void start() {
            // No‑op for the purpose of this test.
        }

        /** Exposes the protected {@code title} field. */
        String getTitle() {
            return this.title;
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
