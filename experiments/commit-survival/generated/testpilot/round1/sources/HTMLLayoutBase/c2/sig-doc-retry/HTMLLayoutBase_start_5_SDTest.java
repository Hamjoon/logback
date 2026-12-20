package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SDTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} required for testing.
     * The abstract methods {@code getPresentationHeader()} and {@code getPresentationFooter()}
     * are implemented with empty strings because the test only verifies the start‑up logic.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        protected String getPresentationHeader() {
            return "";
        }

        @Override
        protected String getPresentationFooter() {
            return "";
        }
    }

    @Test
    public void testStart() throws Exception {
        // Create a concrete instance of HTMLLayoutBase
        TestHTMLLayout layout = new TestHTMLLayout();

        // Supply a mock Context – the layout expects a non‑null context during start()
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Use a very simple pattern that is guaranteed to be parsable
        layout.setPattern("%msg");

        // Invoke the method under test
        layout.start();

        // 1. The layout must report that it has been started
        assertTrue("Layout should be started after a successful start()", layout.isStarted());

        // 2. The private field 'head' (the first Converter in the compiled chain) must be non‑null
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull("The converter chain head should be initialised after start()", head);
    }
}
