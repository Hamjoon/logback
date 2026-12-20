package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link HTMLLayoutBase#getTitle()}.
 *
 * The original test tried to use {@code HTMLLayout}, which does not exist in the
 * {@code ch.qos.logback.core.html} package.  Instead we create a minimal concrete
 * subclass of {@link HTMLLayoutBase} that implements the required abstract
 * {@code doLayout} method.  This allows us to instantiate the class and verify
 * the default title as well as the setter/getter behaviour.
 */
public class HTMLLayoutBase_getTitle_8_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} for testing
     * purposes.  The generic type parameter is {@code Object} because the
     * layout does not depend on the event type for the title tests.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        protected String doLayout(Object event) {
            // The layout of the event is irrelevant for the title tests.
            return "";
        }
    }

    @Test
    public void testGetTitle() {
        // Create a concrete instance of the test layout.
        TestHTMLLayout layout = new TestHTMLLayout();

        // By default the title should be the constant defined in HTMLLayoutBase.
        assertEquals("Logback", layout.getTitle());

        // Change the title and verify that the getter reflects the new value.
        String newTitle = "My Custom Title";
        layout.setTitle(newTitle);
        assertEquals(newTitle, layout.getTitle());
    }
}
