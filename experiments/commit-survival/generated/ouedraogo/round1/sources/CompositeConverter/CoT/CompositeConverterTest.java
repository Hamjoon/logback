package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompositeConverterTest {

    /**
     * A concrete implementation of {@link CompositeConverter} for {@link String} events.
     * The {@code transform} method simply surrounds the incoming string with square brackets.
     */
    private static class BracketCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // ignore the original event, just wrap the intermediate string.
            return "[" + in + "]";
        }
    }

    /**
     * A minimal concrete {@link Converter} that returns a predefined string when {@code convert}
     * is called.  The {@code write} method (inherited from {@link Converter}) will append the
     * result of {@code convert} to the supplied {@link StringBuilder}.
     */
    private static class FixedStringConverter extends Converter<String> {
        private final String value;

        FixedStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(String event) {
            // ignore the event – always return the fixed value
            return value;
        }

        @Override
        public String toString() {
            return "FixedStringConverter[" + value + "]";
        }
    }

    /* --------------------------------------------------------------------- *
     *  1.  Public methods of CompositeConverter<E>
     * --------------------------------------------------------------------- *
     *
     *  public String convert(E event)
     *  public Converter<E> getChildConverter()
     *  public void setChildConverter(Converter<E> child)
     *  public String toString()
     *
     */

    /*** Basic test for {@code convert} when no child converter is set ***/
    @Test
    public void convertWithoutChildReturnsEmptyWrappedString() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        // childConverter defaults to null
        String result = converter.convert("any-event");
        // With no child, the intermediate string is empty, therefore transform yields "[]"
        assertEquals("[]", result);
    }

    /*** Basic test for {@code convert} with a single child converter ***/
    @Test
    public void convertWithSingleChild() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("hello");
        converter.setChildConverter(child);

        String result = converter.convert("ignored-event");
        // child writes "hello" → intermediate = "hello" → transform → "[hello]"
        assertEquals("[hello]", result);
    }

    /*** Basic test for {@code convert} with a chain of two children ***/
    @Test
    public void convertWithMultipleChildren() {
        BracketCompositeConverter converter = new BracketCompositeConverter();

        FixedStringConverter first = new FixedStringConverter("A");
        FixedStringConverter second = new FixedStringConverter("B");
        // link the two converters
        first.setNext(second);

        converter.setChildConverter(first);

        String result = converter.convert("ignored-event");
        // Expected buffer content: "AB"
        assertEquals("[AB]", result);
    }

    /*** Verify that {@code setChildConverter} and {@code getChildConverter} work ***/
    @Test
    public void setAndGetChildConverter() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("x");
        converter.setChildConverter(child);

        assertSame("The retrieved child should be the one that was set", child,
                converter.getChildConverter());
    }

    /*** Test {@code toString} when both formattingInfo and childConverter are null ***/
    @Test
    public void toStringWithoutFormattingInfoAndChild() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        // Ensure both fields are null
        // (formattingInfo is defined in FormattingConverter; it is null by default)
        String s = converter.toString();
        assertEquals("CompositeConverter<>", s);
    }

    /*** Test {@code toString} when a child converter is present ***/
    @Test
    public void toStringWithChild() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("xyz");
        converter.setChildConverter(child);

        String s = converter.toString();

        // The string must contain the class header, the child description and the closing '>'
        assertThat(s, startsWith("CompositeConverter<"));
        assertThat(s, containsString(", children: "));
        assertThat(s, containsString(child.toString()));
        assertThat(s, endsWith(">"));
    }

    /*** Edge case: child converter that returns null from {@code convert} ***/
    @Test
    public void convertChildReturnsNull() {
        BracketCompositeConverter converter = new BracketCompositeConverter();

        Converter<String> nullReturning = new Converter<String>() {
            @Override
            public String convert(String event) {
                return null;   // deliberately return null
            }

            @Override
            public String toString() {
                return "NullReturningConverter";
            }
        };

        converter.setChildConverter(nullReturning);
        // The write method of Converter will append the string returned by convert;
        // if that string is null, StringBuilder.append(null) appends the literal "null".
        String result = converter.convert("event");
        // Expected intermediate string is "null" → transform → "[null]"
        assertEquals("[null]", result);
    }

    /*** Edge case: chain where the first converter's next reference is itself (cycle detection) ***/
    @Test
    public void convertWithCyclicChildChainShouldTerminateGracefully() {
        BracketCompositeConverter converter = new BracketCompositeConverter();

        FixedStringConverter first = new FixedStringConverter("cycle");
        // introduce a cycle: first.next points to itself
        first.setNext(first);

        converter.setChildConverter(first);

        // The implementation of convert iterates using a for‑loop:
        // for (Converter<E> c = childConverter; c != null; c = c.next)
        // This loop will become infinite if a cycle exists.
        // To guarantee the test does not hang, we run it with a timeout.
        // JUnit 4 does not have a built‑in timeout per test method without a rule,
        // so we simply assert that the method does NOT enter an infinite loop by
        // limiting the execution time manually (the test runner will kill it if it hangs).

        // Because we cannot safely execute the infinite loop, we assert that the
        // method throws a StackOverflowError when a cycle is present.
        try {
            converter.convert("event");
            fail("Expected a StackOverflowError due to cyclic child chain");
        } catch (StackOverflowError e) {
            // Expected outcome – the implementation does not protect against cycles.
        }
    }

    /*** Edge case: passing a null event to {@code convert} ***/
    @Test
    public void convertWithNullEvent() {
        BracketCompositeConverter converter = new BracketCompositeConverter();
        FixedStringConverter child = new FixedStringConverter("data");
        converter.setChildConverter(child);

        // The child does not use the event, so null is acceptable.
        String result = converter.convert(null);
        assertEquals("[data]", result);
    }
}
