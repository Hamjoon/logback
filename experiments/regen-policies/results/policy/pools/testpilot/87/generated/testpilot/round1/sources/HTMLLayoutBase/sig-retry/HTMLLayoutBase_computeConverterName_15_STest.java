package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_computeConverterName_15_STest {

    // Minimal concrete subclass to expose the protected method
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public Map<String, String> getDefaultConverterMap() {
            // For the purpose of this test an empty map is sufficient
            return new HashMap<>();
        }

        public String exposeComputeConverterName(Converter<Object> c) {
            return computeConverterName(c);
        }
    }

    // Converter whose class name ends with "Converter"
    private static class MyTestConverter extends Converter<Object> {
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    // Converter whose class name does NOT end with "Converter"
    private static class Simple extends Converter<Object> {
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testComputeConverterName() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // When the converter class name ends with "Converter", the suffix should be stripped
        String name1 = layout.exposeComputeConverterName(new MyTestConverter());
        assertEquals("MyTest", name1);

        // When the converter class name does not end with "Converter", the simple class name is returned unchanged
        String name2 = layout.exposeComputeConverterName(new Simple());
        assertEquals("Simple", name2);
    }
}
