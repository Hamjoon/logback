package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_computeConverterName_15_SBTest {

    /**
     * Concrete subclass of {@link HTMLLayoutBase} that exposes the protected
     * {@code computeConverterName} method for testing.
     */
    private static class TestLayout extends HTMLLayoutBase<Object> {

        // HTMLLayoutBase is abstract – we need to implement its abstract methods.

        // In the current Logback version these methods are not abstract, but we
        // provide simple implementations anyway.
        public String getPresentationHeader() {
            return "";
        }

        public String getPresentationFooter() {
            return "";
        }

        // Required abstract method.
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        // Helper that simply forwards to the protected method.
        public String callComputeConverterName(Converter<Object> c) {
            return computeConverterName(c);
        }
    }

    /**
     * Dummy converter whose class name ends with "Converter".
     */
    private static class MyMessageConverter extends Converter<Object> {
        public void start() { /* no‑op */ }

        public void stop() { /* no‑op */ }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Dummy converter whose class name does **not** contain the word "Converter".
     */
    private static class MySpecial extends Converter<Object> {
        public void start() { /* no‑op */ }

        public void stop() { /* no‑op */ }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testComputeConverterName() {
        TestLayout layout = new TestLayout();

        // Case 1: class name contains "Converter" – the suffix should be stripped.
        String nameWithSuffix = layout.callComputeConverterName(new MyMessageConverter());
        assertEquals("MyMessage", nameWithSuffix);

        // Case 2: class name does not contain "Converter" – the full name should be returned.
        String nameWithoutSuffix = layout.callComputeConverterName(new MySpecial());
        assertEquals("MySpecial", nameWithoutSuffix);
    }
}
