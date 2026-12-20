package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompositeConverterTest {

    /**
     * A concrete CompositeConverter for testing that simply appends a suffix
     * to the intermediate string produced by its child converters.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // simple transformation: wrap the intermediate result
            return "[" + in + "]";
        }
    }

    /**
     * A simple leaf converter that writes a constant string to the buffer.
     */
    private static class ConstantConverter extends Converter<String> {
        private final String constant;

        ConstantConverter(String constant) {
            this.constant = constant;
        }

        @Override
        public String convert(String event) {
            // Not used directly in the tests; write() is overridden.
            return constant;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(constant);
        }
    }

    /**
     * A simple leaf converter that writes the incoming event string to the buffer.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(event);
        }
    }

    @Test
    public void testSetAndGetChildConverter() {
        TestCompositeConverter conv = new TestCompositeConverter();
        ConstantConverter child = new ConstantConverter("child");
        conv.setChildConverter(child);
        assertSame("Getter should return the same instance set via setter", child, conv.getChildConverter());
    }

    @Test
    public void testConvertWithNoChild() {
        TestCompositeConverter conv = new TestCompositeConverter();
        // No child converter set; intermediate string should be empty.
        String result = conv.convert("anyEvent");
        // transform wraps empty string with brackets.
        assertEquals("Transform should be applied to empty intermediate string", "[]", result);
    }

    @Test
    public void testConvertWithSingleChild() {
        TestCompositeConverter conv = new TestCompositeConverter();
        ConstantConverter child = new ConstantConverter("hello");
        conv.setChildConverter(child);

        String result = conv.convert("ignoredEvent");
        // child writes "hello", transform wraps it.
        assertEquals("Result should be transformed child output", "[hello]", result);
    }

    @Test
    public void testConvertWithMultipleChildren() {
        TestCompositeConverter conv = new TestCompositeConverter();

        // First child writes "A"
        ConstantConverter child1 = new ConstantConverter("A");
        // Second child writes "B"
        ConstantConverter child2 = new ConstantConverter("B");
        child1.setNext(child2); // chain them

        conv.setChildConverter(child1);

        String result = conv.convert("event");
        // Expected intermediate: "AB", then transformed.
        assertEquals("Result should combine outputs of both children before transformation", "[AB]", result);
    }

    @Test
    public void testConvertWithEchoChild() {
        TestCompositeConverter conv = new TestCompositeConverter();
        EchoConverter echo = new EchoConverter();
        conv.setChildConverter(echo);

        String event = "payload";
        String result = conv.convert(event);
        // Echo writes the event itself, then transformed.
        assertEquals("Result should contain the original event wrapped by transform", "[payload]", result);
    }

    @Test
    public void testToStringWithoutFormattingInfoAndWithoutChild() {
        TestCompositeConverter conv = new TestCompositeConverter();
        // No formattingInfo, no child
        String s = conv.toString();
        assertThat(s, startsWith("CompositeConverter<"));
        assertThat(s, endsWith(">"));
        assertThat(s, not(containsString("children:")));
    }

    @Test
    public void testToStringWithChild() {
        TestCompositeConverter conv = new TestCompositeConverter();
        ConstantConverter child = new ConstantConverter("xyz");
        conv.setChildConverter(child);

        String s = conv.toString();
        assertThat(s, containsString("children:"));
        // The child’s toString (inherited from Object) will contain its class name
        assertThat(s, containsString(child.getClass().getSimpleName()));
    }

    @Test
    public void testToStringWithFormattingInfo() {
        TestCompositeConverter conv = new TestCompositeConverter();

        // Assuming FormatInfo has a public no‑arg constructor and a sensible toString().
        FormatInfo fmtInfo = new FormatInfo();
        conv.setFormattingInfo(fmtInfo);

        String s = conv.toString();
        assertThat(s, containsString(fmtInfo.toString()));
    }
}
