package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.PatternSyntaxException;

/**
 * Unit tests for {@link ReplacingCompositeConverter}.
 *
 * The public API of {@code ReplacingCompositeConverter} consists of:
 * <ul>
 *   <li>void {@link #start()}</li>
 *   <li>String {@link CompositeConverter#convert(Object)}</li>
 *   <li>Converter<E> {@link CompositeConverter#getChildConverter()}</li>
 *   <li>void {@link CompositeConverter#setChildConverter(Converter)}</li>
 *   <li>String {@link Object#toString()}</li>
 * </ul>
 *
 * The protected {@code transform} method is exercised via a concrete subclass
 * that exposes it for testing.
 */
public class ReplacingCompositeConverterTest {

    /**
     * A concrete subclass that captures error messages and exposes the
     * protected {@code transform} method for direct testing.
     */
    private static class TestableReplacingCompositeConverter extends ReplacingCompositeConverter<String> {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " : " + ex.getMessage());
        }

        /** Returns the captured error messages. */
        List<String> getErrorMessages() {
            return errorMessages;
        }

        /** Convenience wrapper to call the protected {@code transform}. */
        String callTransform(String in) {
            return super.transform(null, in);
        }
    }

    /**
     * Helper to invoke the protected {@code transform} method via reflection.
     * This is used for the scenario where we want to test the method without
     * creating a subclass (demonstrates both approaches).
     */
    private static String invokeTransform(ReplacingCompositeConverter<String> converter,
                                           String in) throws Exception {
        Method m = ReplacingCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, null, in);
    }

    // -----------------------------------------------------------------------
    // 1. Tests for the public start() method – validation of option handling
    // -----------------------------------------------------------------------

    @Test
    public void testStart_WithNullOptionList_ShouldAddErrorAndNotStart() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(null); // option list is null

        converter.start();

        // The converter must not be marked as started
        assertFalse("Converter should not be started when option list is null", converter.isStarted());

        // The appropriate error message must be recorded
        assertThat(converter.getErrorMessages(),
                hasItem("at least two options are expected whereas you have declared none"));
    }

    @Test
    public void testStart_WithLessThanTwoOptions_ShouldAddErrorAndNotStart() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("\\d+")); // only one option

        converter.start();

        assertFalse("Converter should not be started when fewer than two options are supplied", converter.isStarted());

        // Verify that the error mentions the actual number of options (1)
        assertThat(converter.getErrorMessages(),
                hasItem(startsWith("at least two options are expected whereas you have declared only 1as")));
    }

    @Test
    public void testStart_WithValidOptions_ShouldStartSuccessfully() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("\\d+", "#")); // regex and replacement

        converter.start();

        assertTrue("Converter should be started when valid options are supplied", converter.isStarted());
        // No error messages should be recorded
        assertTrue("No errors expected for valid options", converter.getErrorMessages().isEmpty());
    }

    @Test(expected = PatternSyntaxException.class)
    public void testStart_WithInvalidRegex_ShouldThrowPatternSyntaxException() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        // Invalid regex (unclosed character class)
        converter.setOptionList(Arrays.asList("[", "#"));

        // This call should propagate the PatternSyntaxException thrown by Pattern.compile
        converter.start();
    }

    // -----------------------------------------------------------------------
    // 2. Tests for the protected transform() logic (via subclass exposure)
    // -----------------------------------------------------------------------

    @Test
    public void testTransform_ReplacesAllOccurrences() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("\\d+", "#"));
        converter.start();

        String input = "abc123def456ghi";
        String expected = "abc#def#ghi";

        String actual = converter.callTransform(input);
        assertEquals(expected, actual);
    }

    @Test
    public void testTransform_WithNoMatch_ShouldReturnOriginalString() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("XYZ", "abc"));
        converter.start();

        String input = "no matching pattern here";
        String actual = converter.callTransform(input);
        assertEquals(input, actual);
    }

    @Test
    public void testTransform_WithCaptureGroupsAndBackReference() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        // Swap two letters using capture groups
        converter.setOptionList(Arrays.asList("(a)(b)", "$2$1"));
        converter.start();

        String input = "ab";
        String expected = "ba";

        String actual = converter.callTransform(input);
        assertEquals(expected, actual);
    }

    @Test
    public void testTransform_WhenConverterNotStarted_ShouldReturnInputUnchanged() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        // Do NOT call start(); leave the converter in the non‑started state
        String input = "12345";

        // Directly invoke via reflection to avoid subclass helper (demonstrates both ways)
        try {
            String result = invokeTransform(converter, input);
            assertEquals("When not started, transform should return the original string", input, result);
        } catch (Exception e) {
            fail("Reflection invocation of transform failed: " + e);
        }
    }

    // -----------------------------------------------------------------------
    // 3. Tests exercising the public convert() method (inherited from CompositeConverter)
    // -----------------------------------------------------------------------

    /**
     * Minimal concrete child converter that simply returns the event's {@code toString()}.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    @Test
    public void testConvert_UsesChildConverterAndAppliesReplacement() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("foo", "bar"));
        converter.setChildConverter(new EchoConverter()); // child just echoes the event
        converter.start();

        String event = "foo baz foo";
        // Expected: both "foo" occurrences replaced with "bar"
        String expected = "bar baz bar";

        String actual = converter.convert(event);
        assertEquals(expected, actual);
    }

    @Test
    public void testConvert_WithNullChildConverter_ShouldReturnNull() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("x", "y"));
        converter.start();

        // No child converter set – CompositeConverter's default behaviour is to return null.
        // The test ensures that no NullPointerException is thrown.
        assertNull("convert should return null when no child converter is set", converter.convert("any"));
    }

    // -----------------------------------------------------------------------
    // 4. Tests for getter/setter inherited methods (basic sanity checks)
    // -----------------------------------------------------------------------

    @Test
    public void testGetSetChildConverter() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        EchoConverter child = new EchoConverter();

        converter.setChildConverter(child);
        assertSame("The child converter retrieved should be the same instance that was set",
                child, converter.getChildConverter());
    }

    @Test
    public void testToString_NotNull() {
        TestableReplacingCompositeConverter converter = new TestableReplacingCompositeConverter();
        assertNotNull("toString() should never return null", converter.toString());
    }
}
