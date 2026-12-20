package ch.qos.logback.core.pattern;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class ReplacingCompositeConverterTest {

    /**
     * Helper method to create a fresh converter instance.
     */
    private ReplacingCompositeConverter<Object> newConverter() {
        return new ReplacingCompositeConverter<>();
    }

    /* -------------------------------------------------
     * Tests for start()
     * ------------------------------------------------- */

    @Test
    public void start_ShouldNotStart_WhenOptionListIsNull() {
        ReplacingCompositeConverter<Object> conv = newConverter();
        conv.setOptionList(null);               // simulate missing options
        conv.start();

        // The converter must not be marked as started
        assertFalse("Converter should not be started when option list is null", conv.isStarted());
    }

    @Test
    public void start_ShouldNotStart_WhenOptionListHasLessThanTwoElements() {
        ReplacingCompositeConverter<Object> conv = newConverter();
        List<String> opts = Collections.singletonList("\\d+"); // only the regex, no replacement
        conv.setOptionList(opts);
        conv.start();

        assertFalse("Converter should not be started with less than two options", conv.isStarted());
    }

    @Test
    public void start_ShouldInitializePatternAndReplacement_AndStartWhenValidOptionsProvided() {
        ReplacingCompositeConverter<Object> conv = newConverter();
        List<String> opts = Arrays.asList("\\d+", "#");
        conv.setOptionList(opts);
        conv.start();

        assertTrue("Converter should be started with valid options", conv.isStarted());

        // After a successful start, the internal fields must be correctly set.
        // We verify the behaviour via transform rather than reflection.
        String result = conv.transform(null, "abc123def456");
        assertEquals("All digits should be replaced with '#'", "abc#def#", result);
    }

    /* -------------------------------------------------
     * Tests for transform()
     * ------------------------------------------------- */

    @Test
    public void transform_ShouldReturnInputUnchanged_WhenConverterNotStarted() {
        ReplacingCompositeConverter<Object> conv = newConverter();
        // Do NOT call start()
        String input = "no-change-123";
        String output = conv.transform(null, input);
        assertSame("When not started, transform must return the original string instance", input, output);
    }

    @Test
    public void transform_ShouldReplaceAllOccurrences_WithSimpleRegex() {
        ReplacingCompositeConverter<Object> conv = newConverter();
        conv.setOptionList(Arrays.asList("a+", "b"));
        conv.start();

        String input = "aaab a aaaa b";
        String expected = "b b b b b";
        String actual = conv.transform(null, input);
        assertEquals("All runs of 'a' should be replaced by 'b'", expected, actual);
    }

    @Test
    public void transform_ShouldSupportEmptyReplacement_RemovingMatches() {
        ReplacingCompositeConverter<Object> conv = newConverter();
        conv.setOptionList(Arrays.asList("\\s+", "")); // remove all whitespace
        conv.start();

        String input = "a b   c\td";
        String expected = "abcd";
        String actual = conv.transform(null, input);
        assertEquals("Whitespace should be removed completely", expected, actual);
    }

    @Test
    public void transform_ShouldHandleCaptureGroups_InReplacement() {
        ReplacingCompositeConverter<Object> conv = newCompositeWithRegexAndReplacement("(\\d+)", "[$1]");
        conv.start();

        String input = "ID:12345; CODE:678";
        String expected = "ID:[12345]; CODE:[678]";
        String actual = conv.transform(null, input);
        assertEquals("Capture groups should be interpolated correctly", expected, actual);
    }

    @Test
    public void transform_ShouldLeaveStringUnchanged_WhenPatternDoesNotMatch() {
        ReplacingCompositeConverter<Object> conv = newCompositeWithRegexAndReplacement("xyz", "abc");
        conv.start();

        String input = "nothing matches here";
        String actual = conv.transform(null, input);
        assertEquals("String should stay unchanged when pattern does not match", input, actual);
    }

    /* -------------------------------------------------
     * Utility method for tests that need a pre‑configured converter
     * ------------------------------------------------- */
    private ReplacingCompositeConverter<Object> newCompositeWithRegexAndReplacement(String regex, String replacement) {
        ReplacingCompositeConverter<Object> conv = newConverter();
        conv.setOptionList(Arrays.asList(regex, replacement));
        return conv;
    }
}
