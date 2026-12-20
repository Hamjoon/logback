package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class CompositeConverterTest {

    /**
     * A minimal concrete implementation of {@link CompositeConverter}
     * that simply wraps the intermediate result in square brackets.
     */
    private static class BracketCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // The event is not used for this simple test implementation.
            return "[" + in + "]";
        }
    }

    /**
     * A simple {@link Converter} that returns a pre‑defined string
     * when {@link #convert(Object)} is called. The default implementation
     * of {@link Converter#write(java.lang.StringBuilder, Object)} will
     * invoke this method and append the result to the supplied buffer.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String fixed;

        FixedStringConverter(String fixed) {
            this.fixed = fixed;
        }

        @Override
        public String convert(String event) {
            return fixed;
        }

        @Override
        public String toString() {
            // Make the toString deterministic for assertions.
            return "FixedStringConverter(\"" + fixed + "\")";
        }
    }

    @Test
    public void testSetAndGetChildConverter() {
        BracketCompositeConverter composite = new BracketCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("hello");

        // initially null
        assertNull(composite.getChildConverter());

        composite.setChildConverter(child);
        assertSame(child, composite.getChildConverter());

        // replace with another child
        FixedStringConverter other = new FixedStringConverter("world");
        composite.setChildConverter(other);
        assertSame(other, composite.getChildConverter());
    }

    @Test
    public void testConvertWithNoChildren() {
        BracketCompositeConverter composite = new BracketCompositeConverter();

        // No child converter set – the buffer stays empty.
        String result = composite.convert("anyEvent");
        assertEquals("[]", result);
    }

    @Test
    public void testConvertWithMultipleChildren() {
        BracketCompositeConverter composite = new BracketCompositeConverter();

        FixedStringConverter first = new FixedStringConverter("A");
        FixedStringConverter second = new FixedStringConverter("B");
        FixedStringConverter third = new FixedStringConverter("C");

        // Build the chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        composite.setChildConverter(first);

        String result = composite.convert("event");
        // The intermediate string should be "ABC", then wrapped in brackets.
        assertEquals("[ABC]", result);
    }

    @Test
    public void testConvertWithEmptyStringChild() {
        BracketCompositeConverter composite = new BracketCompositeConverter();

        FixedStringConverter empty = new FixedStringConverter("");
        FixedStringConverter nonEmpty = new FixedStringConverter("X");

        empty.setNext(nonEmpty);
        composite.setChildConverter(empty);

        String result = composite.convert("event");
        // Expected intermediate string is "" + "X" = "X"
        assertEquals("[X]", result);
    }

    @Test
    public void testToStringWithoutFormattingInfoAndWithoutChildren() {
        BracketCompositeConverter composite = new BracketCompositeConverter();

        // Both formattingInfo and childConverter are null by default.
        String s = composite.toString();
        assertEquals("CompositeConverter<>", s);
    }

    @Test
    public void testToStringWithFormattingInfoAndChild() {
        BracketCompositeConverter composite = new BracketCompositeConverter();

        // Give the converter a non‑null FormattingInfo instance.
        FormatInfo fmtInfo = new FormatInfo(); // default ctor is sufficient for the test
        composite.setFormattingInfo(fmtInfo);

        FixedStringConverter child = new FixedStringConverter("Y");
        composite.setChildConverter(child);

        String s = composite.toString();

        // The string must start with the class name and contain the formattingInfo
        // representation and the child description.
        assertTrue(s.startsWith("CompositeConverter<"));
        assertTrue(s.contains(child.toString()));
        assertTrue(s.contains(", children: "));
        assertTrue(s.endsWith(">"));
    }

    @Test
    public void testTransformIsAppliedAfterChildrenProcessing() {
        // A converter that returns the literal event string; the composite will
        // prepend and append markers via its transform implementation.
        class IdentityComposite extends CompositeConverter<String> {
            @Override
            protected String transform(String event, String in) {
                // Add markers around the intermediate result.
                return "<" + in + ">";
            }
        }

        IdentityComposite composite = new IdentityComposite();

        FixedStringConverter child1 = new FixedStringConverter("first");
        FixedStringConverter child2 = new FixedStringConverter("second");
        child1.setNext(child2);
        composite.setChildConverter(child1);

        String result = composite.convert("ignoredEvent");
        // Intermediate result = "firstsecond", then transform adds <>
        assertEquals("<firstsecond>", result);
    }
}
