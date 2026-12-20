package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Method;
import java.util.regex.PatternSyntaxException;

/**
 * Unit tests for {@link ReplacingCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal start‑up with valid options</li>
 *   <li>Behaviour when option list is {@code null} or too short</li>
 *   <li>Edge cases such as invalid regex patterns</li>
 *   <li>Transform behaviour before and after the converter is started</li>
 *   <li>Replacement of empty strings and groups</li>
 * </ul>
 */
public class ReplacingCompositeConverterTest {

    /* --------------------------------------------------------------------- */
    /*  1.  Public methods of ReplacingCompositeConverter (extracted list)   */
    /* --------------------------------------------------------------------- */
    // public void start()
    // protected String transform(E event, String in)   <-- protected, tested via reflection
    // (Inherited public methods are not re‑implemented here)

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStartWithNullOptionList_ShouldNotStart() {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // By default the option list is null
        conv.start();
        assertFalse("Converter must not be started when option list is null", conv.isStarted());
    }

    @Test
    public void testStartWithInsufficientOptions_ShouldNotStart() {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setOptionList(Collections.singletonList("\\d+")); // only one option
        conv.start();
        assertFalse("Converter must not be started when less than two options are supplied", conv.isStarted());
    }

    @Test
    public void testStartWithValidOptions_ShouldStartAndTransform() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setOptionList(Arrays.asList("\\d+", "#"));
        conv.start();

        assertTrue("Converter should be started with valid options", conv.isStarted());

        // Use reflection to call the protected transform method
        Method transform = ReplacingCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);
        String input = "abc123def456ghi";
        String expected = "abc#def#ghi";

        String result = (String) transform.invoke(conv, null, input);
        assertEquals("Transformation should replace all digit sequences with '#'", expected, result);
    }

    @Test
    public void testTransformWhenNotStarted_ReturnsInputUnchanged() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // No start() call -> not started
        Method transform = ReplacingCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);
        String input = "nothing changes";
        String result = (String) transform.invoke(conv, null, input);
        assertEquals("When not started, transform must return the original string", input, result);
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case and exception handling tests                           */
    /* --------------------------------------------------------------------- */

    @Test(expected = PatternSyntaxException.class)
    public void testStartWithInvalidRegex_ShouldThrowPatternSyntaxException() {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // '[' is an illegal regex (unclosed character class)
        conv.setOptionList(Arrays.asList("[", "X"));
        conv.start(); // should throw PatternSyntaxException during Pattern.compile
    }

    @Test
    public void testReplaceWithEmptyReplacement_ShouldDeleteMatches() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        conv.setOptionList(Arrays.asList("[aeiou]", "")); // delete all vowels
        conv.start();

        Method transform = ReplacingCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);
        String input = "hello world";
        String expected = "hll wrld";

        String result = (String) transform.invoke(conv, null, input);
        assertEquals("All vowels should be removed", expected, result);
    }

    @Test
    public void testReplaceUsingCaptureGroup_BackreferenceWorks() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // Capture a word and duplicate it with a dash
        conv.setOptionList(Arrays.asList("(\\w+)", "$1-$1"));
        conv.start();

        Method transform = ReplacingCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);
        String input = "cat dog";
        String expected = "cat-cat dog-dog";

        String result = (String) transform.invoke(conv, null, input);
        assertEquals("Capture group backreference should duplicate each word", expected, result);
    }

    @Test
    public void testMultipleOccurrencesAndOverlappingMatches() throws Exception {
        ReplacingCompositeConverter<String> conv = new ReplacingCompositeConverter<>();
        // Replace each 'aa' with 'b'
        conv.setOptionList(Arrays.asList("aa", "b"));
        conv.start();

        Method transform = ReplacingCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        transform.setAccessible(true);
        String input = "aaaaa"; // overlapping: expected result "bb a"? Actually regex engine non‑overlapping, so "aaaaa" -> "bb a"? Let's compute:
        // "aaaaa" -> matches at positions 0-2, 2-4 => result "bb a" (or "bba")
        String expected = "bba";

        String result = (String) transform.invoke(conv, null, input);
        assertEquals("Non‑overlapping replace should handle consecutive matches correctly", expected, result);
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Helper utilities (none needed for this simple class)            */
    /* --------------------------------------------------------------------- */
}
