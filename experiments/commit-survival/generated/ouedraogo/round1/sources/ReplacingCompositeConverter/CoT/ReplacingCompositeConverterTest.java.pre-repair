package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.PatternSyntaxException;

/**
 * Unit tests for {@link ReplacingCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Normal start/transform behaviour</li>
 *   <li>Edge cases such as missing options, malformed regex and
 *       operation when the converter has not been started.</li>
 * </ul>
 */
public class ReplacingCompositeConverterTest {

    /**
     * Helper subclass that records error messages emitted via {@code addError}
     * and exposes the protected {@code transform} method for testing.
     */
    private static class TestReplacingCompositeConverter extends ReplacingCompositeConverter<String> {

        private final List<String> errors = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }

        public List<String> getErrors() {
            return errors;
        }

        /** expose the protected method for direct testing */
        public String callTransform(String event, String in) {
            return super.transform(event, in);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Public methods of ReplacingCompositeConverter (extracted)           */
    /* --------------------------------------------------------------------- */
    // public void start()
    // protected String transform(E event, String in)   // inherited visibility is protected

    /* --------------------------------------------------------------------- */
    /*  Basic happy‑path test: start with valid options and transform input   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStartAndTransform_NormalCase() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("a+", "b")); // regex = a+, replacement = b

        // before start the converter is not started
        assertFalse(converter.isStarted());

        converter.start();

        // after a successful start the converter should be marked as started
        assertTrue(converter.isStarted());

        // transform should replace all occurrences of one or more 'a' with 'b'
        String input = "aaacaaad";
        String expected = "bcbd";
        String actual = converter.callTransform("dummyEvent", input);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /*  Transform when the converter has NOT been started                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTransform_NotStarted_ReturnsInputUnchanged() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        // no start() call
        String input = "anyString";
        String result = converter.callTransform("event", input);
        assertSame("When not started, transform must return the original string", input, result);
    }

    /* --------------------------------------------------------------------- */
    /*  start() with null option list                                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_NullOptionList_AddsError() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        // deliberately do NOT set an option list – it stays null
        converter.start();

        // Expect an error message about missing options
        assertEquals(1, converter.getErrors().size());
        assertTrue(converter.getErrors().get(0).contains("at least two options are expected"));
        // Converter must not be marked as started
        assertFalse(converter.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  start() with fewer than two options                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_InsufficientOptions_AddsError() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("onlyOneOption"));
        converter.start();

        assertEquals(1, converter.getErrors().size());
        assertTrue(converter.getErrors().get(0).contains("only 1"));
        assertFalse(converter.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /*  start() with an invalid regular expression (PatternSyntaxException)  */
    /* --------------------------------------------------------------------- */
    @Test(expected = PatternSyntaxException.class)
    public void testStart_InvalidRegex_ThrowsPatternSyntaxException() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        // "[" is not a valid regex pattern
        converter.setOptionList(Arrays.asList("[", "x"));
        // The start method should propagate the PatternSyntaxException
        converter.start();
    }

    /* --------------------------------------------------------------------- */
    /*  Replacement string that contains a literal '$' (needs escaping)        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTransform_ReplacementWithLiteralDollar() {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        // regex matches the character 'b', replacement is a single literal '$'
        converter.setOptionList(Arrays.asList("b", "$$"));
        converter.start();

        String input = "abcbdb";
        String expected = "a$$c$$d$$";
        String actual = converter.callTransform("event", input);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /*  Verify that the stored regex, replacement and pattern are set          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStart_StoresFieldsCorrectly() throws Exception {
        TestReplacingCompositeConverter converter = new TestReplacingCompositeConverter();
        converter.setOptionList(Arrays.asList("\\d+", "NUM"));
        converter.start();

        // Use reflection to access the package‑private fields
        java.lang.reflect.Field regexField = ReplacingCompositeConverter.class.getDeclaredField("regex");
        java.lang.reflect.Field replField = ReplacingCompositeConverter.class.getDeclaredField("replacement");
        java.lang.reflect.Field patternField = ReplacingCompositeConverter.class.getDeclaredField("pattern");
        regexField.setAccessible(true);
        replField.setAccessible(true);
        patternField.setAccessible(true);

        assertEquals("\\d+", regexField.get(converter));
        assertEquals("NUM", replField.get(converter));
        assertTrue(patternField.get(converter) instanceof java.util.regex.Pattern);
    }
}
