package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CompositeConverter}.
 *
 * The tests use a concrete subclass of {@link CompositeConverter} that implements the
 * abstract {@code transform} method in a deterministic way, together with simple
 * {@link Converter} implementations that write predictable strings to the supplied
 * {@link StringBuilder}.
 */
public class CompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that appends a constant prefix and the event
     * string to the buffer.
     */
    private static class PrefixConverter extends Converter<String> {
        private final String prefix;

        PrefixConverter(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String convert(String event) {
            // Not used in these tests – the {@code write} implementation is what matters.
            return prefix + event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            buf.append(prefix).append(event);
        }
    }

    /**
     * Concrete implementation of {@link CompositeConverter} used for testing.
     * The {@code transform} method simply records the intermediate string and
     * returns it prefixed with {@code "X"} so that the test can verify both the
     * intermediate value and the final output.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        String lastIntermediate = null;

        @Override
        protected String transform(String event, String in) {
            lastIntermediate = in;
            return "X" + in;
        }
    }

    /**
     * PUBLIC METHODS OF CompositeConverter (including signatures)
     *
     * 1. public String convert(E event)
     * 2. public Converter<E> getChildConverter()
     * 3. public void setChildConverter(Converter<E> child)
     * 4. public String toString()
     */

    @Test
    public void testGetSetChildConverter() {
        TestCompositeConverter converter = new TestCompositeConverter();
        PrefixConverter child = new PrefixConverter("c1:");
        converter.setChildConverter(child);
        assertSame("Getter should return the same instance that was set", child, converter.getChildConverter());
    }

    @Test
    public void testConvert_NoChild() {
        TestCompositeConverter converter = new TestCompositeConverter();
        // No childConverter is set – it remains null.
        String result = converter.convert("event");
        // Transform adds a leading "X" to the (empty) intermediate string.
        assertEquals("When no child is present, intermediate string is empty", "X", result);
        assertEquals("Transform should have received empty intermediate string", "", converter.lastIntermediate);
    }

    @Test
    public void testConvert_SingleChild() {
        TestCompositeConverter converter = new TestCompositeConverter();
        PrefixConverter child = new PrefixConverter("c1:");
        converter.setChildConverter(child);

        String result = converter.convert("msg");
        // Expected intermediate: "c1:msg"
        assertEquals("c1:msg", converter.lastIntermediate);
        // Transform prefixes with "X"
        assertEquals("Xc1:msg", result);
    }

    @Test
    public void testConvert_MultipleChildren() {
        TestCompositeConverter converter = new TestCompositeConverter();

        PrefixConverter first = new PrefixConverter("first:");
        PrefixConverter second = new PrefixConverter("second:");

        // Chain the converters: first -> second
        first.setNext(second);
        converter.setChildConverter(first);

        String result = converter.convert("DATA");

        // The write method walks the chain, so both prefixes appear in order.
        assertEquals("first:second:DATA", converter.lastIntermediate);
        assertEquals("Xfirst:second:DATA", result);
    }

    @Test
    public void testToString_NoFormattingInfo_NoChild() {
        TestCompositeConverter converter = new TestCompositeConverter();
        // formattingInfo is null by default; childConverter is also null.
        String s = converter.toString();
        assertTrue("toString should start with class name", s.startsWith("CompositeConverter<"));
        assertTrue("toString should end with '>'", s.endsWith(">"));
        // No child information should be present.
        assertFalse("toString should not contain 'children:' when none are set", s.contains("children:"));
    }

    @Test
    public void testToString_WithChildAndFormattingInfo() {
        TestCompositeConverter converter = new TestCompositeConverter();

        // Create a dummy FormatInfo – the actual class has a public no‑arg constructor.
        FormatInfo fmtInfo = new FormatInfo();
        converter.setFormattingInfo(fmtInfo);

        PrefixConverter child = new PrefixConverter("c:");
        converter.setChildConverter(child);

        String s = converter.toString();

        assertTrue("toString should contain formattingInfo's toString()", s.contains(fmtInfo.toString()));
        assertTrue("toString should contain child information", s.contains("children:"));
        assertTrue("toString should contain child's class name", s.contains(child.getClass().getSimpleName()));
    }

    @Test
    public void testConvert_ChildWriteThrowsRuntimeException() {
        TestCompositeConverter converter = new TestCompositeConverter();

        Converter<String> exploding = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }

            @Override
            public void write(StringBuilder buf, String event) {
                throw new RuntimeException("boom");
            }
        };

        converter.setChildConverter(exploding);

        try {
            converter.convert("any");
            fail("Expected RuntimeException to propagate from child write");
        } catch (RuntimeException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
