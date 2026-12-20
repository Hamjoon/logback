package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link HTMLLayoutBase#computeConverterName(Converter)}.
 */
public class HTMLLayoutBase_computeConverterName_15_SBTest {

    /**
     * Subclass of {@link HTMLLayoutBase} that exposes the protected
     * {@code computeConverterName} method for testing and provides a concrete
     * implementation of the abstract {@code getDefaultConverterMap()} method.
     */
    private static class TestHTMLLayoutBase extends HTMLLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters needed for this test.
            return new HashMap<>();
        }

        String computeConverterNamePublic(Converter<Object> c) {
            return super.computeConverterName(c);
        }
    }

    /**
     * Minimal {@link Converter} implementation whose class name ends with
     * "Converter". The {@code convert} method is never used in this test.
     */
    private static class MessageConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * Minimal {@link Converter} implementation whose class name does **not**
     * contain the word "Converter".
     */
    private static class NoSuffix extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testComputeConverterName() {
        TestHTMLLayoutBase layout = new TestHTMLLayoutBase();

        // Case 1: class name ends with "Converter"
        MessageConverter msgConv = new MessageConverter();
        String name1 = layout.computeConverterNamePublic(msgConv);
        assertEquals("Message", name1);

        // Case 2: class name does not contain "Converter"
        NoSuffix noSuffix = new NoSuffix();
        String name2 = layout.computeConverterNamePublic(noSuffix);
        assertEquals("NoSuffix", name2);
    }
}
