package ch.qos.logback.core.html;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setCssBuilder_4_STest {

    /**
     * Concrete subclass of {@link HTMLLayoutBase} that provides the required
     * abstract method implementation. The implementation simply returns an empty
     * map because the test does not depend on any converters.
     */
    private static class TestLayout extends HTMLLayoutBase<Object> {
        @Override
        protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
            // No converters are needed for this test – an empty map is sufficient.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetCssBuilder() throws Exception {
        // Create a concrete instance of the abstract HTMLLayoutBase using the test subclass
        TestLayout layout = new TestLayout();

        // CssBuilder is a protected static nested class; it can be accessed via the subclass
        TestLayout.CssBuilder builder = new TestLayout.CssBuilder();

        // Invoke the method under test
        layout.setCssBuilder(builder);

        // Use reflection to access the private field that stores the builder
        Field cssBuilderField = HTMLLayoutBase.class.getDeclaredField("cssBuilder");
        cssBuilderField.setAccessible(true);
        Object fieldValue = cssBuilderField.get(layout);

        // Verify that the field now holds the same instance that was passed to setCssBuilder
        assertNotNull("cssBuilder field should not be null after setCssBuilder", fieldValue);
        assertSame("cssBuilder field should reference the builder passed to setCssBuilder",
                builder, fieldValue);
    }
}
