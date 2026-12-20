package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link IdentityCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Identity behaviour of {@code transform}</li>
 *   <li>Handling of {@code null}, empty and special‑character strings</li>
 *   <li>Lifecycle methods inherited from {@link DynamicConverter}</li>
 *   <li>Basic contract of {@link CompositeConverter#convert(Object)} when no child
 *       converter is set (the default implementation should simply delegate to
 *       {@code transform}).</li>
 * </ul>
 *
 * No mocks or custom subclasses of library abstract classes are used – only the
 * concrete class under test and the public API described in the prompt.
 */
public class IdentityCompositeConverterTest {

    /**
     * Helper that creates a fresh, never‑started converter instance.
     */
    private IdentityCompositeConverter<String> newConverter() {
        return new IdentityCompositeConverter<>();
    }

    /** --------------------------------------------------------------------- *
     *  1.  Identity behaviour of {@code transform}
     *  --------------------------------------------------------------------- */

    @Test
    public void transformReturnsSameNonNullString() {
        IdentityCompositeConverter<String> conv = newConverter();
        String input = "logback‑test";
        String result = conv.transform(input, input);
        // The contract of IdentityCompositeConverter is to return the input unchanged.
        // We assert both equality and reference identity.
        assertEquals("Returned string must be equal to the input", input, result);
        assertSame("Returned string must be the same instance as the input", input, result);
    }

    @Test
    public void transformHandlesNullGracefully() {
        IdentityCompositeConverter<String> conv = newConverter();
        assertNull("Transform should return null when both arguments are null",
                conv.transform(null, null));
    }

    @Test
    public void transformPreservesEmptyString() {
        IdentityCompositeConverter<String> conv = newConverter();
        String empty = "";
        String result = conv.transform(empty, empty);
        assertEquals("Empty string must be preserved", empty, result);
        assertSame("Empty string instance must be preserved", empty, result);
    }

    @Test
    public void transformPreservesSpecialCharacters() {
        IdentityCompositeConverter<String> conv = newConverter();
        String special = "åß∂ƒ©™✓\uD83D\uDE00"; // includes Unicode emoji
        String result = conv.transform(special, special);
        assertEquals("String with special characters must be unchanged", special, result);
        assertSame("Reference must be unchanged for special characters", special, result);
    }

    /** --------------------------------------------------------------------- *
     *  2.  Behaviour of {@code convert} when no child converter is set
     *  --------------------------------------------------------------------- */

    @Test
    public void convertWithoutChildDelegatesToTransform() {
        IdentityCompositeConverter<String> conv = newConverter();
        // By default, CompositeConverter has no child converter.
        // The expected behaviour (as defined by the library) is to call
        // {@code transform} with the original event and the result of the
        // (non‑existent) child conversion, which is {@code null}.
        // Therefore the output should be {@code null}.
        // The test asserts that no exception is thrown and the result matches
        // the identity contract (null -> null).
        String result = conv.convert("any event");
        assertNull("convert should return null when child is absent and transform receives null", result);
    }

    /** --------------------------------------------------------------------- *
     *  3.  Lifecycle handling (start / stop / isStarted)
     *  --------------------------------------------------------------------- */

    @Test
    public void lifecycleStartStopWorks() {
        IdentityCompositeConverter<String> conv = newConverter();

        // Initially the component must be stopped.
        assertFalse("Converter must be stopped before start()", conv.isStarted());

        // Start and verify state.
        conv.start();
        assertTrue("Converter must be started after start()", conv.isStarted());

        // Stop and verify state again.
        conv.stop();
        assertFalse("Converter must be stopped after stop()", conv.isStarted());
    }

    /** --------------------------------------------------------------------- *
     *  4.  Interaction with option list (inherited from DynamicConverter)
     *  --------------------------------------------------------------------- */

    @Test
    public void optionListRoundTrip() {
        IdentityCompositeConverter<String> conv = newConverter();
        // Set a simple option list and verify that the getter returns the same list.
        conv.setOptionList(Collections.singletonList("sampleOption"));
        assertEquals("First option should be the one we set",
                "sampleOption", conv.getFirstOption());
        assertEquals("Option list should be exactly what we set",
                Collections.singletonList("sampleOption"), conv.getOptionList());
    }

    /** --------------------------------------------------------------------- *
     *  5.  toString contract – should not be null and contain class name
     *  --------------------------------------------------------------------- */

    @Test
    public void toStringContainsClassName() {
        IdentityCompositeConverter<String> conv = newConverter();
        String description = conv.toString();
        assertNotNull("toString must not return null", description);
        assertTrue("toString should contain the simple class name",
                description.contains(IdentityCompositeConverter.class.getSimpleName()));
    }
}
