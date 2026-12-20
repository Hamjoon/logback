package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBDTest {

    /**
     * A simple converter that records whether its {@code start()} method has been invoked.
     */
    public static class TestConverter extends DynamicConverter<Object> {
        static boolean started = false;

        @Override
        public void start() {
            started = true;
            super.start();
        }

        @Override
        public String convert(Object event) {
            return "";
        }
    }

    /**
     * Concrete HTMLLayoutBase implementation that registers {@link TestConverter}
     * under the conversion word {@code test}.
     */
    public static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        /**
         * The new API requires this method to be implemented. We simply delegate to the
         * superclass implementation.
         */
        @Override
        public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
            return super.getDefaultConverterSupplierMap();
        }

        /**
         * Register the custom converter so that the pattern "%test" can be compiled.
         */
        @Override
        public Map<String, Supplier<DynamicConverter>> getEffectiveConverterMap() {
            Map<String, Supplier<DynamicConverter>> map = super.getEffectiveConverterMap();
            // Register the custom converter using a Supplier.
            map.put("test", TestConverter::new);
            return map;
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------------
        // 1. Successful start – a valid pattern that uses the custom converter.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        TestHTMLLayout layout = new TestHTMLLayout();
        layout.setContext(mockContext);
        layout.setPattern("%test");          // pattern that resolves to TestConverter
        TestConverter.started = false;       // reset flag

        layout.start();

        // The layout should be marked as started.
        assertTrue("Layout should be started for a valid pattern", layout.isStarted());
        // The custom converter's start() method must have been invoked.
        assertTrue("Custom converter should have been started", TestConverter.started);

        // --------------------------------------------------------------------
        // 2. Failure start – an invalid pattern that triggers a ScanException.
        // --------------------------------------------------------------------
        TestHTMLLayout badLayout = new TestHTMLLayout();
        badLayout.setContext(mockContext);
        // "%d{" is an incomplete date conversion and forces a ScanException.
        badLayout.setPattern("%d{");
        TestConverter.started = false; // ensure flag is clear

        badLayout.start();

        // The layout must NOT be marked as started when parsing fails.
        assertFalse("Layout must not be started for an invalid pattern", badLayout.isStarted());
        // No converter should have been started because compilation failed.
        assertFalse("Custom converter must not be started on failure", TestConverter.started);
    }
}
