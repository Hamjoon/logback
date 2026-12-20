package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link ReplacingCompositeConverter}.
 *
 * The tests are organised in the same order as the development steps described
 * in the task:
 *
 * 1.  Extraction of public API.
 * 2.  Basic functionality tests.
 * 3.  Identification of edge‑cases / exception scenarios.
 * 4.  Tests that target those edge‑cases.
 * 5.  All tests merged into a single file.
 *
 * Only the public API that appears in the supplied source code or the listed
 * dependency signatures is used – no additional mocking frameworks are required.
 */
public class ReplacingCompositeConverterTest {

    /** --------------------------------------------------------------------
     *  1.  Public methods of ReplacingCompositeConverter (including inherited ones)
     *  --------------------------------------------------------------------
     *
     *  - void start()
     *  - protected String transform(E event, String in)   // inherited, overridden
     *
     *  The remaining public methods are inherited from CompositeConverter /
     *  DynamicConverter (e.g. setOptionList, getOptionList, isStarted, etc.).
     */

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testStartWithNullOptionList_ShouldNotStart() {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // Do NOT set any option list → getOptionList() returns null
        conv.start();

        assertFalse("Converter should not be started when option list is null", conv.isStarted());
    }

    @Test
    public void testStartWithInsufficientOptions_ShouldNotStart() {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setOptionList(Collections.singletonList("\\d+")); // only one option
        conv.start();

        assertFalse("Converter should not be started when fewer than two options are supplied", conv.isStarted());
    }

    @Test
    public void testStartWithValidOptions_ShouldStartAndTransform() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        List<String> opts = Arrays.asList("\\d+", "#");
        conv.setOptionList(opts);
        conv.start();

        assertTrue("Converter should be started with valid options", conv.isStarted());

        // Use reflection to invoke the protected transform method
        Method transform = ReplacingCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String input = "User123 logged in at 09:30";
        String expected = "User# logged in at #:#";
        String actual = (String) transform.invoke(conv, null, input);

        assertEquals("Transformation should replace all digits with '#'", expected, actual);
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case and exception identification
     *
     *  a)  transform() called before start → should return the original string.
     *  b)  regex that matches nothing → input must stay unchanged.
     *  c)  empty replacement string → matched parts are removed.
     *  d)  replacement containing back‑references (e.g. "$1") → must be honoured.
     *  e)  null input string → Pattern.matcher(null) throws NullPointerException.
     * --------------------------------------------------------------------
     */

    @Test
    public void testTransformWhenNotStarted_ReturnsInputUnchanged() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // No start() call → not started
        Method transform = ReplacingCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String input = "no‑change";
        String result = (String) transform.invoke(conv, null, input);
        assertSame("When not started, transform should return the original string instance", input, result);
    }

    @Test
    public void testTransformWithNonMatchingRegex_LeavesInputUntouched() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setOptionList(Arrays.asList("XYZ", "REPLACED"));
        conv.start();

        Method transform = ReplacingCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String input = "nothing matches here";
        String result = (String) transform.invoke(conv, null, input);
        assertEquals("Input that does not match the regex must be unchanged", input, result);
    }

    @Test
    public void testTransformWithEmptyReplacement_RemovesMatches() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setOptionList(Arrays.asList("[aeiou]", "")); // remove vowels
        conv.start();

        Method transform = ReplacingCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String input = "logback";
        String expected = "lgbck";
        String result = (String) transform.invoke(conv, null, input);
        assertEquals("Vowels should be removed when replacement is empty", expected, result);
    }

    @Test
    public void testTransformWithBackReferenceReplacement() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // Capture a word and surround it with brackets using back‑reference $1
        conv.setOptionList(Arrays.asList("(\\w+)", "[$1]"));
        conv.start();

        Method transform = ReplacingCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        String input = "abc def";
        String expected = "[abc] [def]";
        String result = (String) transform.invoke(conv, null, input);
        assertEquals("Back‑reference replacement should work", expected, result);
    }

    @Test(expected = NullPointerException.class)
    public void testTransformWithNullInput_ShouldThrowNPE() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setOptionList(Arrays.asList("\\d+", "#"));
        conv.start();

        Method transform = ReplacingCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);

        // Passing null as the input string → expect NullPointerException
        transform.invoke(conv, null, null);
    }

    /** --------------------------------------------------------------------
     *  4.  Consolidated test suite (all cases above)
     *  --------------------------------------------------------------------
     *
     *  The above individual tests already form a complete JUnit‑4 test file.
     *  No further merging is required – they are all present in this single class.
     */
}
