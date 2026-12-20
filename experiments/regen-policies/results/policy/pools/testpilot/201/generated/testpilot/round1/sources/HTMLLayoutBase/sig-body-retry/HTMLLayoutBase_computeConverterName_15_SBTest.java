package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_computeConverterName_15_SBTest {

    // Subclass to expose the protected method and satisfy the abstract contract
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {
        @Override
        protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
            // For the purpose of this test we do not need any default converters,
            // so we simply return an empty, immutable map.
            return Collections.emptyMap();
        }

        String exposeComputeConverterName(Converter<Object> c) {
            return computeConverterName(c);
        }
    }

    // Converter whose simple name ends with "Converter"
    private static class MessageConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    // Converter whose simple name does NOT contain "Converter"
    private static class NoSuffix extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    // Converter whose simple name contains "Converter" in the middle
    private static class FooConverterBar extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testComputeConverterName() {
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase();

        // Case 1: name ends with "Converter"
        String name1 = layout.exposeComputeConverterName(new MessageConverter());
        assertEquals("Message", name1);

        // Case 2: name does not contain "Converter"
        String name2 = layout.exposeComputeConverterName(new NoSuffix());
        assertEquals("NoSuffix", name2);

        // Case 3: name contains "Converter" not at the end
        String name3 = layout.exposeComputeConverterName(new FooConverterBar());
        assertEquals("Foo", name3);
    }
}
