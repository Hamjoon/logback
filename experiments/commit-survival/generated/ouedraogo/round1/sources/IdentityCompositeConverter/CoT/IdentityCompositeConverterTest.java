package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link IdentityCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link CompositeConverter} (convert, get/set child).</li>
 *   <li>The protected {@code transform} implementation (identity function).</li>
 *   <li>Edge cases such as {@code null} child converters, {@code null} events and {@code null}
 *       strings returned from a child.</li>
 * </ul>
 */
public class IdentityCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that always returns a predefined string.
     */
    private static class StubConverter extends Converter<String> {
        private final String valueToReturn;

        StubConverter(String valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public String convert(String event) {
            // The stub ignores the event and returns the configured value.
            return valueToReturn;
        }
    }

    /**
     * Subclass exposing the protected {@code transform} method for direct testing.
     */
    private static class ExposedIdentityCompositeConverter extends IdentityCompositeConverter<String> {
        String callTransform(String event, String in) {
            return super.transform(event, in);
        }
    }

    /*** -----------------------------------------------------------------------
     *  1.  Public method signatures (extracted from the class hierarchy)
     * ----------------------------------------------------------------------- */
    // public String convert(E event);
    // public Converter<E> getChildConverter();
    // public void setChildConverter(Converter<E> child);
    // public String toString();

    /*** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testTransformReturnsExactlyTheInputString() {
        ExposedIdentityCompositeConverter conv = new ExposedIdentityCompositeConverter();

        // Normal (non‑null) string
        String input = "sample text";
        assertEquals("transform should return the input unchanged",
                input,
                conv.callTransform("anyEvent", input));

        // Null string – identity should simply pass the null through
        assertNull("transform should return null when input is null",
                conv.callTransform("anyEvent", null));
    }

    @Test
    public void testConvertDelegatesToChildAndReturnsItsResult() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();

        // Child that returns a known value
        StubConverter child = new StubConverter("child‑output");
        conv.setChildConverter(child);

        String result = conv.convert("event‑object");
        assertEquals("convert should return the child converter's output unchanged",
                "child‑output", result);
    }

    @Test
    public void testSetAndGetChildConverter() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();
        StubConverter child = new StubConverter("x");

        conv.setChildConverter(child);
        assertSame("getChildConverter should return the exact instance set earlier",
                child, conv.getChildConverter());
    }

    /*** -----------------------------------------------------------------------
     *  3.  Edge‑case and exception‑handling tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testConvertWithNullChildConverterReturnsNull() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();
        conv.setChildConverter(null);               // explicitly clear any child

        // According to the contract of CompositeConverter, a null child results in a null output.
        // (If the real implementation throws NPE, this test will surface it.)
        assertNull("convert should return null when no child converter is set",
                conv.convert("anyEvent"));
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();

        // Child that deliberately returns null
        StubConverter childReturningNull = new StubConverter(null);
        conv.setChildConverter(childReturningNull);

        assertNull("convert should propagate null returned by the child converter",
                conv.convert("event"));
    }

    @Test
    public void testConvertWithNullEvent() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();

        // Child that does not depend on the event value
        StubConverter child = new StubConverter("fixed");
        conv.setChildConverter(child);

        // Passing null as the event should not affect the outcome
        assertEquals("convert should work even when the event argument is null",
                "fixed", conv.convert(null));
    }

    @Test
    public void testToStringDoesNotThrowAndReturnsNonNull() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();
        String s = conv.toString();
        assertNotNull("toString should never return null", s);
    }

    /*** -----------------------------------------------------------------------
     *  4.  Additional sanity checks (life‑cycle methods inherited from DynamicConverter)
     * ----------------------------------------------------------------------- */

    @Test
    public void testLifeCycleStartStopBehaviour() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();

        // start() should set the started flag to true
        conv.start();
        assertTrue("Converter should be started after start()", conv.isStarted());

        // stop() should reset the flag
        conv.stop();
        assertFalse("Converter should not be started after stop()", conv.isStarted());
    }

    @Test
    public void testOptionListPropagation() {
        IdentityCompositeConverter<String> conv = new IdentityCompositeConverter<>();

        // Set a simple option list and verify it can be retrieved
        java.util.List<String> options = java.util.Collections.singletonList("opt1");
        conv.setOptionList(options);
        assertEquals("First option should be the one we set", "opt1", conv.getFirstOption());
        assertSame("Option list reference should be preserved", options, conv.getOptionList());
    }
}
