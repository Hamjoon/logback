package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests the {@link CompositeConverter#convert(Object)} method.
 */
public class CompositeConverter_convert_1_SBTest {

    /**
     * A concrete CompositeConverter that simply prefixes the transformed string.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // simple deterministic transformation for verification
            return "transformed:" + in;
        }

        // expose the protected childConverter field for test setup
        void setChildConverter(Converter<Object> child) {
            this.childConverter = child;
        }
    }

    /**
     * Simple converter that appends a fixed string and then delegates to the next converter.
     */
    private static class AppendConverter extends Converter<Object> {
        private final String text;

        AppendConverter(String text) {
            this.text = text;
        }

        @Override
        public void write(StringBuilder sbuf, Object event) {
            sbuf.append(text);
            if (next != null) {
                next.write(sbuf, event);
            }
        }
    }

    @Test
    public void testConvert() {
        // --- arrange ---------------------------------------------------------
        // event that will be passed through the converter chain
        final Object event = new Object();

        // create two simple converters that append "A" and "B"
        AppendConverter child1 = new AppendConverter("A");
        AppendConverter child2 = new AppendConverter("B");

        // link the chain: child1 -> child2 -> null
        child1.next = child2;   // protected field, accessible because we are in the same package
        child2.next = null;

        // instantiate the concrete CompositeConverter and inject the chain
        TestCompositeConverter converter = new TestCompositeConverter();
        converter.setChildConverter(child1);

        // --- act -------------------------------------------------------------
        String result = converter.convert(event);

        // --- assert ----------------------------------------------------------
        // Expected intermediary string is "AB", transformed result is prefixed
        assertThat(result, is("transformed:AB"));
    }
}
