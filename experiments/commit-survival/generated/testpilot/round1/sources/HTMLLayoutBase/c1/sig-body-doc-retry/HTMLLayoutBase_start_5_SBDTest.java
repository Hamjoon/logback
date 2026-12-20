package ch.qos.logback.core.html;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBDTest {

    /**
     * A minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it and invoke {@code start()}. The abstract methods that need
     * to be supplied are {@code getContentType()} and {@code getDefaultConverterMap()}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getContentType() {
            // The actual value is irrelevant for the test – we just need a concrete
            // implementation.
            return "text/html";
        }

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // Provide the minimal set of converters required for the pattern used
            // in the test. The classic {@code %msg} conversion word maps to the
            // MessageConverter class.
            Map<String, String> map = new HashMap<>();
            map.put("msg", "ch.qos.logback.classic.pattern.MessageConverter");
            return map;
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
