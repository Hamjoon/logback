package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Test class for {@link HTMLLayoutBase#computeConverterName(Converter)}.
 */
public class HTMLLayoutBase_computeConverterName_15_STest {

    /**
     * Concrete subclass exposing the protected {@code computeConverterName} method for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        // expose the protected method as public for the test
        public String computeConverterNamePublic(Converter<Object> c) {
            return super.computeConverterName(c);
        }

        @Override
        public String doLayout(Object event) {
            // not used in this test
            return null;
        }

        /**
         * Provide a minimal implementation of the abstract method required by
         * {@link HTMLLayoutBase}. For the purpose of this test an empty map is sufficient.
         */
        @Override
        protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
            return new HashMap<>();
        }
    }

    /**
     * Simple converter used to verify the naming convention.
     */
    private static class MyTestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Another converter whose simple name already ends with "Converter".
     */
    private static class DateConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testComputeConverterName() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // Test with a regular converter name ending with "Converter"
        String name1 = layout.computeConverterNamePublic(new MyTestConverter());
        assertEquals("mytest", name1);

        // Test with a converter whose simple name is exactly "DateConverter"
        String name2 = layout.computeConverterNamePublic(new DateConverter());
        assertEquals("date", name2);

        // Verify that the method never returns null and always lower‑cases the result
        assertNotNull(name1);
        assertNotNull(name2);
        assertTrue(name1.equals(name1.toLowerCase()));
        assertTrue(name2.equals(name2.toLowerCase()));
    }
}
