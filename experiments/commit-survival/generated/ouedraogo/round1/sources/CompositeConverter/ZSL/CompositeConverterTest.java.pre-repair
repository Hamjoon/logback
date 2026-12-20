package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a predefined string.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            // ignore the event, just return the fixed value
            return value;
        }

        @Override
        public String toString() {
            return "FixedStringConverter[" + value + "]";
        }
    }

    /**
     * Concrete implementation of {@link CompositeConverter} that simply
     * surrounds the intermediate result with square brackets.
     */
    private static class BracketCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // ignore the event, just add brackets around the intermediate string
            return "[" + in + "]";
        }

        @Override
        public String toString() {
            // use the implementation from CompositeConverter (inherit behaviour)
            return super.toString();
        }
    }

    @Test
    public void testSetAndGetChildConverter() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("X");
        converter.setChildConverter(child);
        assertSame("getChildConverter should return the same instance set via setChildConverter",
                child, converter.getChildConverter());
    }

    @Test
    public void testConvertWithNoChild() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        // No child converter set (null)
        String result = converter.convert("anyEvent");
        // Transform should be applied to an empty string
        assertEquals("Transform should wrap empty string with brackets", "[]", result);
    }

    @Test
    public void testConvertWithSingleChild() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("Hello");
        converter.setChildConverter(child);

        String result = converter.convert("event");
        // Expected: child writes "Hello", then transform adds brackets
        assertEquals("Transform should wrap child's output", "[Hello]", result);
    }

    @Test
    public void testConvertWithMultipleChildrenChain() {
        BracketCompositeConverter converter = new BracketCompositeConverter();

        FixedStringConverter first = new FixedStringConverter("A");
        FixedStringConverter second = new FixedStringConverter("B");
        FixedStringConverter third = new FixedStringConverter("C");

        // Build the chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        converter.setChildConverter(first);

        String result = converter.convert("ignoredEvent");
        // Expected concatenation: "ABC", then wrapped with brackets
        assertEquals("All child converters should be invoked in order and result transformed",
                "[ABC]", result);
    }

    @Test
    public void testToStringIncludesFormattingInfoAndChild() {
        BracketCompositeConverter converter = new BracketCompositeConverter();

        // Set a dummy FormattingInfo; the actual content is not important for the test
        FormatInfo fmtInfo = new FormatInfo();
        converter.setFormattingInfo(fmtInfo);

        FixedStringConverter child = new FixedStringConverter("child");
        converter.setChildConverter(child);

        String description = converter.toString();

        // Verify the beginning of the string
        assertTrue("toString should start with class name and '<'",
                description.startsWith("CompositeConverter<"));

        // Verify that formattingInfo's toString representation appears (FormatInfo overrides toString)
        assertThat("toString should contain the formattingInfo representation",
                description, containsString(fmtInfo.toString()));

        // Verify that the child converter's toString appears
        assertThat("toString should contain the child converter representation",
                description, containsString(child.toString()));

        // Verify that the string ends with '>'
        assertTrue("toString should end with '>'", description.endsWith(">"));
    }

    @Test
    public void testToStringWithoutFormattingInfoOrChild() {
        BracketCompositeConverter converter = new BracketCompositeConverter();

        // No formattingInfo and no child set
        String description = converter.toString();

        // Should contain only the class name and empty brackets
        assertEquals("CompositeConverter<>", description);
    }
}
