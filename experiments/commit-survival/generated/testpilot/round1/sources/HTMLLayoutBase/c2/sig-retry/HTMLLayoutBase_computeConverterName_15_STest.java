package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link HTMLLayoutBase#computeConverterName(Converter)}.
 */
public class HTMLLayoutBase_computeConverterName_15_STest {

    /**
     * Subclass of {@link HTMLLayoutBase} that makes the protected
     * {@code computeConverterName} method accessible for testing and provides
     * a concrete implementation of the abstract {@code getDefaultConverterMap}
     * method.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters are needed for this test.
            return new HashMap<>();
        }

        String exposeComputeConverterName(Converter<Object> c) {
            return super.computeConverterName(c);
        }
    }

    /**
     * Converter whose class name ends with the conventional "Converter" suffix.
     * The suffix should be stripped and the remaining part lower‑cased.
     */
    private static class FooBarConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }
    }

    /**
     * Converter whose class name does **not** end with "Converter".
     * The whole simple class name should be lower‑cased.
     */
    private static class Simple extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }
    }

    @Test
    public void testComputeConverterName() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Case 1: class name ends with "Converter"
        FooBarConverter fooBar = new FooBarConverter();
        String name1 = layout.exposeComputeConverterName(fooBar);
        assertEquals("foobar", name1);

        // Case 2: class name does not end with "Converter"
        Simple simple = new Simple();
        String name2 = layout.exposeComputeConverterName(simple);
        assertEquals("simple", name2);
    }
}
