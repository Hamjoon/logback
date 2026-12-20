package ch.qos.logback.core.pattern;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReplacingCompositeConverterTest {

    /**
     * A thin concrete subclass that exposes the protected {@code transform}
     * method and captures error messages produced by {@code addError}.
     */
    private static class TestReplacingCompositeConverter<E> extends ReplacingCompositeConverter<E> {

        private final List<String> errorMessages = new ArrayList<>();

        /** expose {@code transform} for testing */
        public String doTransform(E event, String in) {
            return super.transform(event, in);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // capture the message; the throwable is not needed for these tests
            errorMessages.add(msg);
        }

        public List<String> getErrorMessages() {
            return errorMessages;
        }
    }

    @Test
    public void startShouldFailWhenOptionListIsNull() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        conv.setOptionList(null);               // simulate missing options
        conv.start();

        // No start should have been performed
        assertFalse("Converter must not be started", conv.isStarted());

        // Exactly one error message should be recorded
        List<String> errors = conv.getErrorMessages();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("none"));
    }

    @Test
    public void startShouldFailWhenLessThanTwoOptionsProvided() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        conv.setOptionList(Collections.singletonList("regexOnly"));
        conv.start();

        assertFalse("Converter must not be started", conv.isStarted());

        List<String> errors = conv.getErrorMessages();
        assertEquals(1, errors.size());
        String msg = errors.get(0);
        assertTrue("Error must mention the number of options supplied", msg.contains("only 1"));
        assertTrue("Error must contain the supplied option list", msg.contains("[regexOnly]"));
    }

    @Test
    public void startShouldSucceedWithValidOptions() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        List<String> opts = Arrays.asList("a+", "b");
        conv.setOptionList(opts);
        conv.start();

        assertTrue("Converter should be started", conv.isStarted());
        assertTrue("No error messages should be recorded", conv.getErrorMessages().isEmpty());

        // Verify that internal fields are correctly initialised (via reflection)
        // pattern should be compiled from the first option
        // replacement should be the second option
        // Since fields are package‑private we can access them directly
        assertEquals("a+", conv.regex);
        assertEquals("b", conv.replacement);
        assertNotNull("Pattern must be compiled", conv.pattern);
        assertEquals(Pattern.compile("a+").pattern(), conv.pattern.pattern());
    }

    @Test
    public void transformShouldReturnInputWhenNotStarted() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        // deliberately do NOT call start()
        String input = "abc123";
        String result = conv.doTransform(new Object(), input);
        assertEquals("When not started, transform must return the original string", input, result);
    }

    @Test
    public void transformShouldReplaceAllOccurrencesAccordingToPattern() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        conv.setOptionList(Arrays.asList("a+", "b"));
        conv.start(); // now started

        String input = "aaacaaab";
        String expected = "bcbb"; // "aaa" -> "b", "c" unchanged, "aaa" -> "b", "b" unchanged
        String result = conv.doTransform(new Object(), input);
        assertEquals(expected, result);
    }

    @Test
    public void transformShouldHandleCaptureGroupsInReplacement() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        conv.setOptionList(Arrays.asList("(\\d+)", "num:$1"));
        conv.start();

        String input = "value 123 and 456";
        String expected = "value num:123 and num:456";
        String result = conv.doTransform(new Object(), input);
        assertEquals(expected, result);
    }

    @Test
    public void transformShouldWorkWithSpecialReplacementCharacters() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        // Replace backslashes with forward slashes
        conv.setOptionList(Arrays.asList("\\\\", "/"));
        conv.start();

        String input = "C:\\\\temp\\\\file.txt";
        String expected = "C:/temp/file.txt";
        String result = conv.doTransform(new Object(), input);
        assertEquals(expected, result);
    }

    @Test
    public void startShouldLeaveConverterUnstartedWhenRegexIsInvalid() {
        TestReplacingCompositeConverter<Object> conv = new TestReplacingCompositeConverter<>();
        // an invalid regex pattern (unclosed character class)
        conv.setOptionList(Arrays.asList("[invalid", "x"));
        try {
            conv.start();
            // Pattern.compile throws PatternSyntaxException, which propagates.
            // If we reach here, the test should fail.
            fail("Expected PatternSyntaxException to be thrown");
        } catch (java.util.regex.PatternSyntaxException e) {
            // Expected path – the converter should not be marked as started.
            assertFalse(conv.isStarted());
            // No error message is added by our subclass because the exception occurs
            // before addError is invoked.
        }
    }
}
