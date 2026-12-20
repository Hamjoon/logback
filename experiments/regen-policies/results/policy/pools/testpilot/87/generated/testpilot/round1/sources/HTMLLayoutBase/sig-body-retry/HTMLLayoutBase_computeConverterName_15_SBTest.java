package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Fixed test for {@link HTMLLayoutBase#computeConverterName(Converter)}.
 */
public class HTMLLayoutBase_computeConverterName_15_SBTest {

    /**
     * Subclass that makes the protected {@code computeConverterName} method public
     * so it can be exercised from the test.
     */
    private static class TestLayout extends HTMLLayoutBase<Object> {

        /** Required abstract method from {@link HTMLLayoutBase}. */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            // The map is not used by the method under test, so an empty map is sufficient.
            return Collections.emptyMap();
        }

        /** Expose the protected method for testing. */
        public String computeName(Converter<Object> c) {
            return super.computeConverterName(c);
        }
    }

    /** Simple converter whose class name ends with "Converter". */
    private static class FooConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /** Converter whose class name does NOT contain the word "Converter". */
    private static class Bar extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /** Converter whose class name is exactly "Converter". */
    private static class Converter extends ch.qos.logback.core.pattern.Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testComputeConverterName() {
        TestLayout layout = new TestLayout();

        // Case 1: class name ends with "Converter" → prefix should be returned.
        String fooName = layout.computeName(new FooConverter());
        assertEquals("Foo", fooName);

        // Case 2: class name does not contain "Converter" → full class name should be returned.
        String barName = layout.computeName(new Bar());
        assertEquals("Bar", barName);

        // Case 3: class name is exactly "Converter" → index is 0, substring(0,0) yields empty string.
        String exactName = layout.computeName(new Converter());
        assertEquals("", exactName);
    }
}
