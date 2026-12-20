package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SDTest {

    /**
     * Simple concrete implementation of {@link HTMLLayoutBase} used only for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getContentType() {
            return "text/html";
        }

        /**
         * The real {@code HTMLLayoutBase} requires subclasses to provide a map of default
         * converter suppliers. For the purpose of these tests an empty map is sufficient.
         */
        @Override
        protected Map<String, Supplier<ch.qos.logback.core.pattern.Converter<Object>>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }
    }

    /**
     * Verifies that {@link HTMLLayoutBase#start()} correctly initializes the layout when a valid
     * pattern is supplied and that it fails to start when the pattern cannot be parsed.
     */
    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1) Successful start with a valid pattern
        // --------------------------------------------------------------------
        HTMLLayoutBase<?> validLayout = new TestHTMLLayout();
        // mock a Context – the layout only needs a non‑null context
        Context mockContext = Mockito.mock(Context.class);
        validLayout.setContext(mockContext);
        // a simple, well‑formed pattern
        validLayout.setPattern("%msg");
        // invoke the method under test
        validLayout.start();

        // the layout must report that it is started
        assertTrue("Layout should be started with a valid pattern", validLayout.isStarted());

        // the internal converter chain (field named 'head') must have been created
        Field headField = LayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(validLayout);
        assertNotNull("Converter chain (head) must not be null after successful start", head);

        // --------------------------------------------------------------------
        // 2) Unsuccessful start with an invalid pattern
        // --------------------------------------------------------------------
        HTMLLayoutBase<?> invalidLayout = new TestHTMLLayout();
        invalidLayout.setContext(mockContext);
        // an intentionally malformed pattern – the parser will throw ScanException
        invalidLayout.setPattern("%invalid{");
        invalidLayout.start();

        // the layout must *not* be started
        assertFalse("Layout should not be started when the pattern cannot be parsed", invalidLayout.isStarted());

        // the converter chain must remain null
        Object invalidHead = headField.get(invalidLayout);
        assertNull("Converter chain (head) must be null after failed start", invalidHead);
    }
}
