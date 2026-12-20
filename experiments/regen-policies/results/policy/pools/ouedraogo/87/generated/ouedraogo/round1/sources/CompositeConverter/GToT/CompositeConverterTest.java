package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API: {@code convert}, {@code getChildConverter},
 *       {@code setChildConverter}, {@code toString}</li>
 *   <li>Typical use – a single child converter</li>
 *   <li>Multiple chained child converters</li>
 *   <li>Edge cases – no child, null child, null event</li>
 * </ul>
 *
 * A minimal concrete subclass of {@link CompositeConverter} is provided
 * together with a tiny {@link Converter} implementation that can be
 * chained via {@link Converter#setNext(Converter)}.
 */
public class CompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that writes a constant string.
     */
    private static class SimpleConverter extends Converter<String> {
        private final String payload;
        private final String name;

        SimpleConverter(String payload, String name) {
            this.payload = payload;
            this.name = name;
        }

        @Override
        public String convert(String event) {
            // Not used by CompositeConverter; we only need write().
            return payload;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            // Ignoring the event – we just append the fixed payload.
            buf.append(payload);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Concrete implementation of {@link CompositeConverter} used for testing.
     * The {@code transform} method simply wraps the intermediate string with
     * delimiters so that we can verify that it has been invoked.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // Guard against null event – the contract of CompositeConverter does not forbid it.
            return "T[" + (in == null ? "null" : in) + "]";
        }
    }

    /**
     * Verify that {@code setChildConverter} stores the child and that
     * {@code getChildConverter} returns the same instance.
     */
    @Test
    public void testGetSetChildConverter() {
        TestCompositeConverter cc = new TestCompositeConverter();
        SimpleConverter child = new SimpleConverter("x", "ChildX");
        cc.setChildConverter(child);
        assertSame("The retrieved child should be the same instance that was set",
                child, cc.getChildConverter());

        // Setting to null must be allowed and result in a null child.
        cc.setChildConverter(null);
        assertNull("Child converter should be null after being cleared", cc.getChildConverter());
    }

    /**
     * Convert with a single child converter. The child writes "hello".
     * The transform method wraps the result, so we expect "T[hello]".
     */
    @Test
    public void testConvertSingleChild() {
        TestCompositeConverter cc = new TestCompositeConverter();
        SimpleConverter child = new SimpleConverter("hello", "SingleChild");
        cc.setChildConverter(child);

        String result = cc.convert("ignored-event");
        assertEquals("Transform should wrap the child's output", "T[hello]", result);
    }

    /**
     * Convert with two chained child converters. The first writes "A",
     * the second writes "B". Expected intermediate string is "AB".
     */
    @Test
    public void testConvertMultipleChildren() {
        TestCompositeConverter cc = new TestCompositeConverter();

        SimpleConverter first = new SimpleConverter("A", "First");
        SimpleConverter second = new SimpleConverter("B", "Second");
        first.setNext(second);               // chain: first -> second
        cc.setChildConverter(first);

        String result = cc.convert("any-event");
        assertEquals("Transform should wrap concatenated child output", "T[AB]", result);
    }

    /**
     * Convert when no child converter is present.
     * The intermediate buffer stays empty, so {@code transform} receives an empty string.
     */
    @Test
    public void testConvertNoChild() {
        TestCompositeConverter cc = new TestCompositeConverter();
        // No child is set – default is null.
        String result = cc.convert("event");
        assertEquals("Transform should receive empty string when there is no child", "T[]", result);
    }

    /**
     * Convert with a null event. The child converters ignore the event,
     * therefore the only thing we can verify is that no NullPointerException
     * is thrown and that {@code transform} receives the correct intermediate string.
     */
    @Test
    public void testConvertNullEvent() {
        TestCompositeConverter cc = new TestCompositeConverter();
        SimpleConverter child = new SimpleConverter("nullEvent", "NullEventChild");
        cc.setChildConverter(child);

        // Passing null as the event should not cause an exception.
        String result = cc.convert(null);
        assertEquals("Transform should wrap the child's output even when event is null",
                "T[nullEvent]", result);
    }

    /**
     * Verify the {@code toString} representation.
     * It should contain the class name, the optional formattingInfo (if any)
     * and, when a child is present, the child's {@code toString()} value.
     */
    @Test
    public void testToStringContainsChild() {
        TestCompositeConverter cc = new TestCompositeConverter();

        // No child – string should not contain the "children:" marker.
        String noChildStr = cc.toString();
        assertTrue("toString should contain the class name", noChildStr.contains("CompositeConverter"));
        assertFalse("toString should not mention children when none are set",
                noChildStr.contains("children:"));

        // Add a child and verify its name appears.
        SimpleConverter child = new SimpleConverter("x", "MyChild");
        cc.setChildConverter(child);
        String withChildStr = cc.toString();
        assertTrue("toString should mention children after a child is set",
                withChildStr.contains("children:"));
        assertTrue("toString should contain the child's toString() value",
                withChildStr.contains("MyChild"));
    }
}
