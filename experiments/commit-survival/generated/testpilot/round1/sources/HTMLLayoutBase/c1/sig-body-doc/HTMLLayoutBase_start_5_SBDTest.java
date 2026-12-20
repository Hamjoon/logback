package ch.qos.logback.core.html;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBDTest {

    /**
     * A minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it and invoke {@code start()}. The only abstract method that
     * needs to be supplied is {@code getContentType()}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String getContentType() {
            // The actual value is irrelevant for the test – we just need a concrete
            // implementation.
            return "text/html";
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange: create a concrete layout, give it a simple, valid pattern and a context.
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setContext(new ContextBase());
        layout.setPattern("%msg");               // a valid pattern that the parser can handle
        // Act: start the layout
        layout.start();

        // Assert: the layout should be marked as started.
        assertTrue("Layout should be started after a successful start()", layout.isStarted());

        // Additionally, verify that the internal converter chain (the 'head' field) has been built.
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull("Converter chain head should not be null after successful start()", head);
    }
}
