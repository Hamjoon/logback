package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Test for {@link PatternLayoutBase#writeLoopOnConverters(Object)}.
 */
public class PatternLayoutBase_writeLoopOnConverters_5_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code head} field and the
     * {@code writeLoopOnConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        void setHead(Converter<String> head) {
            this.head = head;
        }

        // expose the protected method
        @Override
        public String writeLoopOnConverters(String event) {
            return super.writeLoopOnConverters(event);
        }

        // required abstract method – the test does not need any defaults
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    /**
     * Simple converter that appends a fixed piece of text to the supplied
     * {@link StringBuilder}. It ignores the event object.
     */
    private static class FixedTextConverter extends Converter<String> {
        private final String text;

        FixedTextConverter(String text) {
            this.text = text;
        }

        @Override
        public void write(StringBuilder sb, String event) {
            sb.append(text);
        }

        // required abstract method – not used in this test
        @Override
        public String convert(String event) {
            return text;
        }
    }

    @Test
    public void testWriteLoopOnConverters() {
        // Arrange: create a layout and a chain of two converters
        TestPatternLayout layout = new TestPatternLayout();

        FixedTextConverter first = new FixedTextConverter("Hello");
        FixedTextConverter second = new FixedTextConverter("World");
        first.setNext(second);               // link the converters
        layout.setHead(first);               // set the head of the chain

        // Act: invoke the method under test
        String result = layout.writeLoopOnConverters("any-event");

        // Assert: the result should be the concatenation of the two fixed texts
        assertEquals("HelloWorld", result);
    }
}
