package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class CompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that appends a predefined string
     * to the supplied {@link StringBuilder}.  The {@code convert} method is
     * not used by the test – only {@code write} matters for the composite
     * conversion logic.
     */
    private static class SimpleWriteConverter extends Converter<String> {
        private final String text;
        private SimpleWriteConverter(String text) {
            this.text = text;
        }
        @Override
        public String convert(String event) {
            // Not used in this test; return the text for completeness.
            return text;
        }
        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(text);
        }
    }

    /**
     * Concrete implementation of {@link CompositeConverter} used for testing.
     * The {@code transform} implementation simply delegates to a provided
     * {@link TransformStrategy}.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {

        /** Strategy that decides how the intermediary string is transformed. */
        interface TransformStrategy {
            String apply(String event, String in);
        }

        private final TransformStrategy strategy;

        private TestCompositeConverter(TransformStrategy strategy) {
            this.strategy = strategy;
        }

        @Override
        protected String transform(String event, String in) {
            return strategy.apply(event, in);
        }
    }

    @Test
    public void testConvertSingleChild() {
        // child that writes "hello"
        SimpleWriteConverter child = new SimpleWriteConverter("hello");

        // transform appends an exclamation mark
        TestCompositeConverter converter = new TestCompositeConverter(
                (event, in) -> in + "!"
        );
        converter.setChildConverter(child);

        String result = converter.convert("ignored-event");
        assertEquals("hello!", result);
    }

    @Test
    public void testConvertMultipleChildren() {
        // first child writes "foo", second child writes "bar"
        SimpleWriteConverter child1 = new SimpleWriteConverter("foo");
        SimpleWriteConverter child2 = new SimpleWriteConverter("bar");
        child1.setNext(child2); // chain them

        // transform upper‑cases the whole string
        TestCompositeConverter converter = new TestCompositeConverter(
                (event, in) -> in.toUpperCase()
        );
        converter.setChildConverter(child1);

        String result = converter.convert("event");
        assertEquals("FOOBAR", result);
    }

    @Test
    public void testGetSetChildConverter() {
        SimpleWriteConverter child = new SimpleWriteConverter("x");
        TestCompositeConverter converter = new TestCompositeConverter(
                (event, in) -> in
        );

        // initially null
        assertNull(converter.getChildConverter());

        converter.setChildConverter(child);
        assertSame(child, converter.getChildConverter());
    }

    @Test
    public void testToStringIncludesFormattingInfoAndChild() {
        // Prepare formattingInfo – the concrete class has a default constructor.
        FormatInfo fmtInfo = new FormatInfo();
        // Prepare a child converter whose toString we can recognise.
        SimpleWriteConverter child = new SimpleWriteConverter("c");

        TestCompositeConverter converter = new TestCompositeConverter(
                (event, in) -> in
        );
        converter.setFormattingInfo(fmtInfo);
        converter.setChildConverter(child);

        String s = converter.toString();

        // Basic structure check
        assertTrue(s.startsWith("CompositeConverter<"));
        assertTrue(s.endsWith(">"));

        // The formattingInfo's toString should appear (it is non‑null)
        assertTrue(s.contains(fmtInfo.toString()));

        // The child's toString should appear
        assertTrue(s.contains(child.toString()));
    }

    @Test
    public void testToStringWhenNoFormattingInfoOrChild() {
        TestCompositeConverter converter = new TestCompositeConverter(
                (event, in) -> in
        );

        // Neither formattingInfo nor child is set
        String s = converter.toString();

        // Should still be a valid representation
        assertEquals("CompositeConverter<>", s);
    }
}
