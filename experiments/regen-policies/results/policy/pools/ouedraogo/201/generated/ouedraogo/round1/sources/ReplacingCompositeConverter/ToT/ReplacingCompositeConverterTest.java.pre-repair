package ch.qos.logback.core.pattern;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReplacingCompositeConverterTest {

    /**
     * Helper subclass that records error messages instead of delegating to the
     * default ContextAware implementation. This allows us to assert that the
     * correct error messages are produced without needing a full Logback
     * Context infrastructure.
     */
    private static class TestableReplacingCompositeConverter<E> extends ReplacingCompositeConverter<E> {
        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    @Test
    public void start_WithNullOptionList_ShouldAddErrorAndNotStart() {
        TestableReplacingCompositeConverter<Object> converter = new TestableReplacingCompositeConverter<>();
        // Do NOT set any option list – it stays null
        converter.start();

        assertFalse("Converter must not be started when option list is null", converter.isStarted());
        assertThat(converter.getLastErrorMessage(),
                containsString("at least two options are expected whereas you have declared none"));
    }

    @Test
    public void start_WithLessThanTwoOptions_ShouldAddErrorAndNotStart() {
        TestableReplacingCompositeConverter<Object> converter = new TestableReplacingCompositeConverter<>();
        List<String> options = Collections.singletonList("onlyOneOption");
        converter.setOptionList(options);
        converter.start();

        assertFalse("Converter must not be started when fewer than two options are supplied", converter.isStarted());
        assertThat(converter.getLastErrorMessage(),
                allOf(
                        containsString("at least two options are expected whereas you have declared only 1"),
                        containsString("[onlyOneOption]")
                ));
    }

    @Test
    public void start_WithValidOptions_ShouldInitializeFieldsAndStart() {
        TestableReplacingCompositeConverter<Object> converter = new TestableReplacingCompositeConverter<>();
        List<String> options = Arrays.asList("\\d+", "#NUM#");
        converter.setOptionList(options);
        converter.start();

        assertTrue("Converter should be started with valid options", converter.isStarted());
        assertEquals("Regex field must be set from first option", "\\d+", converter.regex);
        assertEquals("Replacement field must be set from second option", "#NUM#", converter.replacement);
        assertNotNull("Pattern must be compiled from the regex", converter.pattern);
        // a quick sanity check that the compiled pattern works as expected
        assertTrue("Compiled pattern should match a digit", converter.pattern.matcher("5").find());
    }

    @Test
    public void transform_WhenStarted_ShouldReplaceAllMatches() {
        TestableReplacingCompositeConverter<Object> converter = new TestableReplacingCompositeConverter<>();
        converter.setOptionList(Arrays.asList("cat", "dog"));
        converter.start();

        String input = "cat, catapult, concatenate, cat!";
        String expected = "dog, dogapult, dogenate, dog!";

        String actual = converter.transform(null, input);
        assertEquals("All occurrences of the regex should be replaced", expected, actual);
    }

    @Test
    public void transform_WithRegexContainingMetaCharacters_ShouldHandleProperly() {
        TestableReplacingCompositeConverter<Object> converter = new TestableReplacingCompositeConverter<>();
        // regex that matches a literal dot '.' character
        converter.setOptionList(Arrays.asList("\\.", "_dot_"));
        converter.start();

        String input = "a.b.c";
        String expected = "a_dot_b_dot_c";

        assertEquals("Literal dot should be replaced", expected, converter.transform(null, input));
    }

    @Test
    public void transform_WhenNotStarted_ShouldReturnInputUnchanged() {
        TestableReplacingCompositeConverter<Object> converter = new TestableReplacingCompositeConverter<>();
        // No start() call – converter remains not started
        String input = "nothing should change";
        String result = converter.transform(null, input);
        assertSame("When not started, transform must return the original input reference", input, result);
    }

    @Test
    public void transform_WithMultipleOccurrencesAndOverlappingPatterns_ShouldReplaceAll() {
        TestableReplacingCompositeConverter<Object> converter = new TestableReplacingCompositeConverter<>();
        // Replace 'aa' with 'b'
        converter.setOptionList(Arrays.asList("aa", "b"));
        converter.start();

        String input = "aaaaa"; // positions: [aa][aa]a -> expected "bb a" -> "bba"
        String expected = "bba";

        assertEquals("All non‑overlapping matches must be replaced", expected, converter.transform(null, input));
    }
}
