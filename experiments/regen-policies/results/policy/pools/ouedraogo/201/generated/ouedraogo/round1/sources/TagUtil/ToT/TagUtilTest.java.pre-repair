package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TagUtil}.
 *
 * The test cases were collaboratively designed by three imagined experts:
 *
 * <ul>
 *   <li><b>Expert A</b> – focused on typical usage (uppercase → lowercase conversion).</li>
 *   <li><b>Expert B</b> – added edge‑cases (single‑character tags, already‑lowercase tags).</li>
 *   <li><b>Expert C</b> – examined error scenarios (empty or {@code null} tags).</li>
 * </ul>
 *
 * Each expert contributed one test per method; after discussion the final suite
 * combines all of them. No mocking is used – real {@link Model} instances are created
 * via the public constructor and configured with {@code setTag}.
 */
public class TagUtilTest {

    /**
     * Typical case: the tag starts with an upper‑case letter and should be
     * transformed to lower‑case while preserving the rest of the string.
     */
    @Test
    public void unifiedTag_convertsFirstCharToLowerCase_whenUpperCase() {
        Model model = new Model();
        model.setTag("Info");
        String result = TagUtil.unifiedTag(model);
        assertEquals("info", result);
    }

    /**
     * Edge case: the tag already starts with a lower‑case letter – the method
     * should return the original string unchanged.
     */
    @Test
    public void unifiedTag_returnsSameString_whenFirstCharAlreadyLowerCase() {
        Model model = new Model();
        model.setTag("debug");
        String result = TagUtil.unifiedTag(model);
        assertEquals("debug", result);
    }

    /**
     * Edge case: a single‑character tag that is upper‑case should be lower‑cased.
     */
    @Test
    public void unifiedTag_handlesSingleCharUpperCase() {
        Model model = new Model();
        model.setTag("A");
        String result = TagUtil.unifiedTag(model);
        assertEquals("a", result);
    }

    /**
     * Edge case: a single‑character tag that is lower‑case should be returned as‑is.
     */
    @Test
    public void unifiedTag_handlesSingleCharLowerCase() {
        Model model = new Model();
        model.setTag("z");
        String result = TagUtil.unifiedTag(model);
        assertEquals("z", result);
    }

    /**
     * Error scenario: an empty tag leads to {@link StringIndexOutOfBoundsException}
     * because {@code charAt(0)} is invalid. The test verifies that the exception is
     * indeed thrown.
     */
    @Test
    public void unifiedTag_throwsException_whenTagIsEmpty() {
        Model model = new Model();
        model.setTag("");
        try {
            TagUtil.unifiedTag(model);
            fail("Expected StringIndexOutOfBoundsException for empty tag");
        } catch (StringIndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }

    /**
     * Error scenario: a {@code null} tag causes a {@link NullPointerException}
     * when the method attempts to call {@code charAt(0)}. The test confirms this
     * behaviour.
     */
    @Test
    public void unifiedTag_throwsException_whenTagIsNull() {
        Model model = new Model();
        model.setTag(null);
        try {
            TagUtil.unifiedTag(model);
            fail("Expected NullPointerException for null tag");
        } catch (NullPointerException e) {
            // Expected exception – test passes
        }
    }
}
