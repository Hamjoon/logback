package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.PatternSyntaxException;

import static org.junit.Assert.*;

public class ReplacingCompositeConverterTest {

    /**
     * A concrete subclass that records error messages so that the test can
     * verify that {@code addError(..)} was invoked with the expected text.
     */
    private static class TestReplacingCompositeConverter extends ReplacingCompositeConverter<Object> {
        private final List<String> errorMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            // still delegate to the super implementation so that the internal
            // started flag handling remains unchanged.
            super.addError(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }

        // expose the protected {@code transform} method for direct testing
        public String invokeTransform(Object event, String in) {
            return super.transform(event, in);
        }
    }

    // -----------------------------------------------------------------------
    //  Public method: start()
    // -----------------------------------------------------------------------

    @Test
    public void testStart_WithNullOptionList_ShouldAddErrorAndNotStart() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        // option list is null (the default state)
        conv.setOptionList(null);

        conv.start();

        assertFalse("Converter must not be started when option list is null", conv.isStarted());
        assertTrue("An error message must be recorded",
                conv.getErrorMessages().stream()
                        .anyMatch(m -> m.contains("at least two options are expected whereas you have declared none")));
    }

    @Test
    public void testStart_WithLessThanTwoOptions_ShouldAddErrorAndNotStart() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        conv.setOptionList(Collections.singletonList("onlyOneOption"));
        conv.start();

        assertFalse("Converter must not be started when fewer than two options are supplied", conv.isStarted());
        assertTrue("Error must mention the actual number of supplied options",
                conv.getErrorMessages().stream()
                        .anyMatch(m -> m.contains("only 1as")));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testStart_WithInvalidRegex_ShouldPropagatePatternSyntaxException() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        // an illegal regex (unclosed character class)
        conv.setOptionList(Arrays.asList("[unclosed", "replacement"));
        conv.start(); // should throw PatternSyntaxException
    }

    @Test
    public void testStart_WithValidOptions_ShouldInitializeAndStart() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        conv.setOptionList(Arrays.asList("foo", "bar"));
        conv.start();

        assertTrue("Converter must be started after valid options", conv.isStarted());
        // No error messages should have been recorded
        assertTrue("No error messages expected for valid configuration", conv.getErrorMessages().isEmpty());

        // Verify the actual transformation works as expected
        String result = conv.invokeTransform(null, "foofoo");
        assertEquals("All occurrences of the regex must be replaced", "barbar", result);
    }

    // -----------------------------------------------------------------------
    //  Protected method (exposed via subclass): transform()
    // -----------------------------------------------------------------------

    @Test
    public void testTransform_WhenNotStarted_ShouldReturnInputUnchanged() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        // deliberately do NOT call start()
        String input = "unchanged";
        String out = conv.invokeTransform(null, input);
        assertSame("When not started, transform must return the original string instance", input, out);
    }

    @Test
    public void testTransform_WithMultipleMatches_ShouldReplaceAll() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        conv.setOptionList(Arrays.asList("a+", "X"));
        conv.start();

        String input = "aaabaaa";
        String expected = "XbX";
        assertEquals("All contiguous groups of 'a' must be replaced by 'X'", expected, conv.invokeTransform(null, input));
    }

    @Test
    public void testTransform_WithEmptyReplacement_ShouldDeleteMatches() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        conv.setOptionList(Arrays.asList("\\d", "")); // remove every digit
        conv.start();

        String input = "a1b2c3";
        String expected = "abc";
        assertEquals("Digits must be removed", expected, conv.invokeTransform(null, input));
    }

    @Test
    public void testTransform_WithCaptureGroupReferenceInReplacement_ShouldExpandCorrectly() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        conv.setOptionList(Arrays.asList("(\\d+)", "num=$1"));
        conv.start();

        String input = "value12 and 34";
        String expected = "valuenum=12 and num=34";
        assertEquals("Capture group reference must be expanded", expected, conv.invokeTransform(null, input));
    }

    @Test(expected = NullPointerException.class)
    public void testTransform_WithNullInput_ShouldThrowNPE() {
        TestReplacingCompositeConverter conv = new TestReplacingCompositeConverter();

        conv.setOptionList(Arrays.asList(".*", "x"));
        conv.start();

        // Passing null as the string to transform must result in NPE from Pattern.matcher()
        conv.invokeTransform(null, null);
    }
}
