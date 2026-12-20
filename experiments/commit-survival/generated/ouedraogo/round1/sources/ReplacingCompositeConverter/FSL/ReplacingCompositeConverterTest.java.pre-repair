package ch.qos.logback.core.pattern;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * Comprehensive tests for {@link ReplacingCompositeConverter}.
 *
 * The tests verify:
 * <ul>
 *   <li>Behaviour of {@code start()} when option list is {@code null},
 *       when it contains fewer than two elements, and when it is valid.</li>
 *   <li>That {@code transform()} returns the original string when the converter
 *       has not been started.</li>
 *   <li>Correct regex replacement logic, including multiple matches,
 *       back‑references and special characters.</li>
 * </ul>
 *
 * No library classes are mocked except the concrete {@link ReplacingCompositeConverter}
 * itself (via a Mockito spy) to capture calls to {@code addError}. All other objects are
 * real instances created through their public APIs.
 */
public class ReplacingCompositeConverterTest {

    /**
     * When no option list is supplied {@code start()} must record an error and the
     * converter must stay in the non‑started state.  The {@code transform()} method
     * should then return its input unchanged.
     */
    @Test
    public void testStartWithNullOptionList() {
        // Create a spy so we can verify the call to addError()
        ReplacingCompositeConverter<Object> converter = Mockito.spy(new ReplacingCompositeConverter<>());

        // Do NOT set an option list – getOptionList() will return null
        converter.start();

        // Verify that an appropriate error message was added
        verify(converter).addError(contains("none"));
        // The converter must not be marked as started
        assertFalse("Converter should not be started when option list is null", converter.isStarted());

        // transform() should return the original string unchanged
        String input = "unchanged";
        assertEquals("When not started transform must return the original string",
                     input, converter.transform(null, input));
    }

    /**
     * When fewer than two options are supplied {@code start()} must record an error
     * and the converter must remain stopped.
     */
    @Test
    public void testStartWithInsufficientOptions() {
        ReplacingCompositeConverter<Object> converter = Mockito.spy(new ReplacingCompositeConverter<>());

        // Supply only one option (the regex, but no replacement)
        List<String> oneOption = Collections.singletonList("\\d+");
        converter.setOptionList(oneOption);
        converter.start();

        // Verify that an error mentioning the count (1) is recorded
        verify(converter).addError(contains("only 1"));
        assertFalse("Converter should not be started with insufficient options", converter.isStarted());

        // transform() must still return the original string unchanged
        String input = "12345";
        assertEquals(input, converter.transform(null, input));
    }

    /**
     * With a valid option list the converter must start successfully and perform
     * the expected replacement.
     */
    @Test
    public void testStartWithValidOptionsAndSimpleReplacement() {
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<>();

        // Regex: one or more 'a', replacement: 'b'
        List<String> options = Arrays.asList("a+", "b");
        converter.setOptionList(options);
        converter.start();

        assertTrue("Converter should be started with valid options", converter.isStarted());

        // Simple replacement
        assertEquals("b", converter.transform(null, "a"));
        assertEquals("bb", converter.transform(null, "aa"));
        // Non‑matching part stays unchanged
        assertEquals("cb", converter.transform(null, "caa"));
    }

    /**
     * Verify that {@code transform()} works with multiple occurrences of the pattern.
     */
    @Test
    public void testTransformMultipleOccurrences() {
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<>();

        // Replace every occurrence of "cat" with "dog"
        converter.setOptionList(Arrays.asList("cat", "dog"));
        converter.start();

        String input = "catcatcat";
        String expected = "dogdogdog";
        assertEquals(expected, converter.transform(null, input));
    }

    /**
     * Verify that back‑references in the replacement string are honoured.
     */
    @Test
    public void testTransformWithCaptureGroupsAndBackReference() {
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<>();

        // Capture two number groups and swap them in the replacement
        converter.setOptionList(Arrays.asList("(\\d+)-(\\d+)", "$2-$1"));
        converter.start();

        String input = "123-456";
        String expected = "456-123";
        assertEquals(expected, converter.transform(null, input));
    }

    /**
     * Ensure that when the converter has not been started {@code transform()}
     * returns the input unchanged even if the regex would otherwise match.
     */
    @Test
    public void testTransformWhenNotStarted() {
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<>();

        // Do NOT call start()
        String input = "foofoo";
        assertEquals("When not started, transform must return the original string",
                     input, converter.transform(null, input));
    }

    /**
     * Verify that special regex characters are treated correctly.
     */
    @Test
    public void testTransformWithSpecialRegexCharacters() {
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<>();

        // Escape dot so it matches a literal '.' character
        converter.setOptionList(Arrays.asList("\\.", "_"));
        converter.start();

        String input = "a.b.c";
        String expected = "a_b_c";
        assertEquals(expected, converter.transform(null, input));
    }

    /**
     * Verify that an empty replacement string removes the matched text.
     */
    @Test
    public void testTransformWithEmptyReplacement() {
        ReplacingCompositeConverter<Object> converter = new ReplacingCompositeConverter<>();

        // Remove all digits
        converter.setOptionList(Arrays.asList("\\d", ""));
        converter.start();

        String input = "a1b2c3";
        String expected = "abc";
        assertEquals(expected, converter.transform(null, input));
    }
}
