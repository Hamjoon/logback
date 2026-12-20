package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link HTMLLayoutBase#setTitle(String)}.
 * <p>
 * {@code HTMLLayoutBase} is abstract, so we provide a minimal concrete
 * implementation that satisfies all abstract methods. The implementation
 * does not affect the behaviour under test – we only need an instance to
 * invoke {@code setTitle} and inspect the private {@code title} field via
 * reflection.
 */
public class HTMLLayoutBase_setTitle_7_SDTest {

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} used only for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        @Override
        public String doLayout(Object event) {
            // No actual layout needed for this test.
            return "";
        }
    }

    @Test
    public void testSetTitle() throws Exception {
        // Create a concrete instance of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new TestHTMLLayout();

        // Access the private 'title' field via reflection.
        Field titleField = HTMLLayoutBase.class.getDeclaredField("title");
        titleField.setAccessible(true);

        // Verify the default title.
        assertEquals("Logback Log Messages", titleField.get(layout));

        // Set a new title and verify.
        String customTitle = "My Custom HTML Log Title";
        layout.setTitle(customTitle);
        assertEquals(customTitle, titleField.get(layout));

        // Set title to null and verify that the field becomes null.
        layout.setTitle(null);
        assertNull(titleField.get(layout));
    }
}
