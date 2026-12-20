package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CompositeConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>public method signatures</li>
 *   <li>normal behaviour of {@code convert}, {@code getChildConverter},
 *       {@code setChildConverter} and {@code toString}</li>
 *   <li>edge cases such as a {@code null} child converter, multiple chained
 *       children and a {@code null} event argument.</li>
 * </ul>
 */
public class CompositeConverterTest {

    /**
     * Simple concrete {@link Converter} used in the tests.
     * It appends a fixed string to the supplied {@link StringBuilder}.
     */
    private static class SimpleStringConverter extends Converter<String> {
        private final String payload;

        SimpleStringConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            // Not used by CompositeConverter; we provide a deterministic implementation.
            return payload;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            // The event is ignored – the converter just writes its payload.
            buf.append(payload);
        }

        @Override
        public String toString() {
            return "SimpleStringConverter{" + payload + '}';
        }
    }

    /**
     * Minimal concrete subclass of {@link CompositeConverter}.
     * The {@code transform} implementation simply returns the intermediate
     * string in upper‑case – this makes the behaviour easy to assert.
     */
    private static class UpperCaseCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // The transformation does not depend on the original event.
            return in.toUpperCase();
        }
    }

    // -------------------------------------------------------------------------
    //  Public method signatures (extracted for documentation)
    // -------------------------------------------------------------------------
    // String convert(E event)
    // String transform(E event, String in)            // abstract, protected
    // Converter<E> getChildConverter()
    // void setChildConverter(Converter<E> child)
    // String toString()

    // -------------------------------------------------------------------------
    //  Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testConvert_NoChild_ReturnsEmptyString() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        // childConverter is null by default
        String result = converter.convert("anyEvent");
        assertEquals("When no child is present the intermediate string is empty, "
                     + "so the transformed result must also be empty.", "", result);
    }

    @Test
    public void testConvert_SingleChild_TransformsCorrectly() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("abc");
        converter.setChildConverter(child);

        String result = converter.convert("ignoredEvent");
        assertEquals("Single child writes \"abc\"; after upper‑casing the result must be \"ABC\".",
                     "ABC", result);
    }

    @Test
    public void testConvert_MultipleChildren_ConcatenatesInOrder() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        SimpleStringConverter first = new SimpleStringConverter("ab");
        SimpleStringConverter second = new SimpleStringConverter("cd");
        SimpleStringConverter third = new SimpleStringConverter("ef");

        // Chain the converters: first -> second -> third
        first.setNext(second);
        second.setNext(third);

        converter.setChildConverter(first);

        String result = converter.convert("event");
        // Expected intermediate string: "ab" + "cd" + "ef" = "abcdef"
        // After transformation to upper case: "ABCDEF"
        assertEquals("All children must be visited in order and their output concatenated.",
                     "ABCDEF", result);
    }

    @Test
    public void testConvert_NullEvent_DoesNotThrow() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("xyz");
        converter.setChildConverter(child);

        // The child does not use the event object, therefore a null event is safe.
        String result = converter.convert(null);
        assertEquals("With a single child the result should be the upper‑cased payload.", "XYZ", result);
    }

    @Test
    public void testGetSetChildConverter() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("test");
        converter.setChildConverter(child);
        assertSame("Getter must return the exact instance set via the setter.", child,
                   converter.getChildConverter());
    }

    @Test
    public void testToString_WithChild() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter child = new SimpleStringConverter("foo");
        converter.setChildConverter(child);

        String description = converter.toString();

        // The string should contain the class name and the child description.
        assertTrue("toString must start with the class identifier.",
                   description.startsWith("CompositeConverter<"));
        assertTrue("toString must contain the child converter's toString representation.",
                   description.contains("children: " + child.toString()));
        assertTrue("toString must end with a closing angle bracket.", description.endsWith(">"));
    }

    @Test
    public void testToString_WithoutChild() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();

        String description = converter.toString();

        assertTrue("Even without a child, toString must start with the class identifier.",
                   description.startsWith("CompositeConverter<"));
        assertFalse("When no child is present the string must not contain the word \"children\".",
                    description.contains("children:"));
        assertTrue("toString must end with a closing angle bracket.", description.endsWith(">"));
    }

    // -------------------------------------------------------------------------
    //  Edge‑case and defensive‑programming tests
    // -------------------------------------------------------------------------

    @Test
    public void testConvert_ChildWritesEmptyString() {
        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        SimpleStringConverter emptyChild = new SimpleStringConverter("");
        converter.setChildConverter(emptyChild);

        String result = converter.convert("event");
        // Empty intermediate => empty after transformation
        assertEquals("", result);
    }

    @Test
    public void testConvert_ChildThrowsRuntimeException_IsPropagated() {
        // A converter that deliberately throws an exception inside write()
        class ExplodingConverter extends Converter<String> {
            @Override public String convert(String event) { return null; }

            @Override public void write(StringBuilder buf, String event) {
                throw new IllegalStateException("boom");
            }
        }

        UpperCaseCompositeConverter converter = new UpperCaseCompositeConverter();
        converter.setChildConverter(new ExplodingConverter());

        try {
            converter.convert("event");
            fail("The exception thrown by a child converter should propagate to the caller.");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
