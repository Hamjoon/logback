package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class HTMLLayoutBase_setTitle_7_SBTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it and exercise {@code setTitle}/{@code getTitle}.
     */
    private static class DummyHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No real layout needed for this test.
            return "";
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // The HTML layout does not need any converters for this test.
            return new HashMap<>();
        }
    }

    @Test
    public void testSetTitle() {
        DummyHTMLLayout layout = new DummyHTMLLayout();

        // Initially the title should be null.
        assertNull("Title should be null before it is set", layout.getTitle());

        // Set a non‑null title and verify it is stored correctly.
        String firstTitle = "My Test Title";
        layout.setTitle(firstTitle);
        assertEquals("Title should match the value set", firstTitle, layout.getTitle());

        // Overwrite with an empty string.
        layout.setTitle("");
        assertEquals("Title should be an empty string after being set to \"\"", "", layout.getTitle());

        // Finally set the title back to null.
        layout.setTitle(null);
        assertNull("Title should be null after being set to null", layout.getTitle());
    }
}
