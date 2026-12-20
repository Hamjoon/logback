package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic {@code convert} logic with no child, a single child and a chain of children</li>
 *   <li>the {@code getChildConverter} / {@code setChildConverter} contract</li>
 *   <li>the {@code toString} representation with and without formattingInfo and child converters</li>
 *   <li>that the event object is correctly forwarded to child converters</li>
 * </ul>
 */
public class CompositeConverterTest {

    /**
     * Minimal concrete subclass of {@link CompositeConverter} that simply returns the
     * intermediate string unchanged (identity transform).  This allows us to focus the
     * tests on the behaviour of {@code CompositeConverter} itself, not on a custom
     * transformation.
     */
    private static class IdentityCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // identity – return the string built by the child converters unchanged
            return in;
        }
    }

    /**
     * Minimal concrete subclass of {@link CompositeConverter} that converts the
     * intermediate string to upper‑case.  Used to verify that {@code transform}
     * is indeed invoked.
     */
    private static class UpperCaseCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            return in == null ? null : in.toUpperCase();
        }
    }

    /**
     * Simple {@link Converter} implementation that always writes a predefined
     * string to the supplied {@link StringBuilder}.  It also records the last
     * event it received so that the test can assert that the correct event object
     * is forwarded.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;
        private String lastEvent;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            // simply return the fixed string; the base class' write() method will
            // append this value to the buffer.
            this.lastEvent = event;
            return value;
        }

        String getLastEvent() {
            return lastEvent;
        }

        @Override
        public String toString() {
            return "FixedStringConverter[" + value + "]";
        }
    }

    @Test
    public void testConvertWithNoChildReturnsEmptyString() {
        IdentityCompositeConverter conv = new IdentityCompositeConverter();
        // No child converter is set – the loop in CompositeConverter.convert() is skipped.
        String result = conv.convert("anyEvent");
        assertEquals("When no child is present the intermediate string is empty", "", result);
    }

    @Test
    public void testConvertWithSingleChildUsesTransform() {
        UpperCaseCompositeConverter conv = new UpperCaseCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("abc");
        conv.setChildConverter(child);

        String result = conv.convert("event");
        // The child writes "abc", the transform makes it upper‑case.
        assertEquals("abc".toUpperCase(), result);
    }

    @Test
    public void testConvertWithMultipleChildrenChain() {
        UpperCaseCompositeConverter conv = new UpperCaseCompositeConverter();

        FixedStringConverter first = new FixedStringConverter("a");
        FixedStringConverter second = new FixedStringConverter("b");
        FixedStringConverter third = new FixedStringConverter("c");

        // Build the chain: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        conv.setChildConverter(first);

        String result = conv.convert("myEvent");
        // Expected intermediate string: "abc", transformed to upper case: "ABC"
        assertEquals("ABC", result);
    }

    @Test
    public void testChildConverterIsPropagatedCorrectly() {
        IdentityCompositeConverter conv = new IdentityCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("payload");
        conv.setChildConverter(child);

        assertSame("getChildConverter should return the same instance that was set",
                child, conv.getChildConverter());
    }

    @Test
    public void testEventIsForwardedToChildConverters() {
        UpperCaseCompositeConverter conv = new UpperCaseCompositeConverter();

        FixedStringConverter child1 = new FixedStringConverter("x");
        FixedStringConverter child2 = new FixedStringConverter("y");

        child1.setNext(child2);
        conv.setChildConverter(child1);

        String testEvent = "EVENT-123";
        conv.convert(testEvent);

        assertEquals("First child must receive the original event", testEvent, child1.getLastEvent());
        assertEquals("Second child must receive the original event", testEvent, child2.getLastEvent());
    }

    @Test
    public void testToStringWithoutFormattingInfoOrChild() {
        IdentityCompositeConverter conv = new IdentityCompositeConverter();
        String s = conv.toString();

        assertTrue("toString should start with class name and opening bracket",
                s.startsWith("CompositeConverter<"));
        assertTrue("toString should end with closing bracket", s.endsWith(">"));
        assertFalse("When no formattingInfo is set, its string representation must not appear",
                s.contains("formattingInfo"));
        assertFalse("When no child is set, the string must not contain ', children:'",
                s.contains(", children:"));
    }

    @Test
    public void testToStringWithFormattingInfoAndChild() {
        UpperCaseCompositeConverter conv = new UpperCaseCompositeConverter();

        // FormattingInfo has a public no‑arg constructor in the real library.
        // If the constructor signature changes, this test will need to be adapted.
        FormatInfo fmt = new FormatInfo();
        conv.setFormattingInfo(fmt);

        FixedStringConverter child = new FixedStringConverter("z");
        conv.setChildConverter(child);

        String s = conv.toString();

        assertTrue("String must contain the formattingInfo's toString()", s.contains(fmt.toString()));
        assertTrue("String must contain the child converter representation", s.contains(child.toString()));
        assertTrue("String must contain the literal ', children:' marker",
                s.contains(", children: "));
    }
}
