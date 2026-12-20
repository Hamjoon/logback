package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TagUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour when the first character of the tag is uppercase.</li>
 *   <li>Behaviour when the first character is already lowercase.</li>
 *   <li>Single‑character tags (both upper‑ and lower‑case).</li>
 *   <li>Tags that start with a non‑letter character.</li>
 *   <li>Edge cases: empty string and {@code null} tag values.</li>
 *   <li>Ensuring that {@code unifiedTag} does **not** modify the original {@link Model} instance.</li>
 * </ul>
 */
public class TagUtilTest {

    /**
     * Helper creates a {@link Model} with the supplied tag.
     */
    private Model modelWithTag(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    @Test
    public void whenTagStartsWithUpperCase_thenFirstCharIsLowerCased() {
        Model model = modelWithTag("HelloWorld");
        String result = TagUtil.unifiedTag(model);
        assertEquals("helloWorld", result);
        // original model must stay unchanged
        assertEquals("HelloWorld", model.getTag());
    }

    @Test
    public void whenTagStartsWithLowerCase_thenTagIsReturnedUnchanged() {
        Model model = modelWithTag("world");
        String result = TagUtil.unifiedTag(model);
        assertEquals("world", result);
        assertEquals("world", model.getTag());
    }

    @Test
    public void whenTagIsSingleUpperCaseLetter_thenResultIsLowerCaseLetter() {
        Model model = modelWithTag("A");
        String result = TagUtil.unifiedTag(model);
        assertEquals("a", result);
        assertEquals("A", model.getTag());
    }

    @Test
    public void whenTagIsSingleLowerCaseLetter_thenResultIsSameLetter() {
        Model model = modelWithTag("z");
        String result = TagUtil.unifiedTag(model);
        assertEquals("z", result);
        assertEquals("z", model.getTag());
    }

    @Test
    public void whenTagStartsWithNonLetter_thenTagIsReturnedUnchanged() {
        Model model = modelWithTag("1Test");
        String result = TagUtil.unifiedTag(model);
        assertEquals("1Test", result);
        assertEquals("1Test", model.getTag());
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void whenTagIsEmptyString_thenCharAtThrowsException() {
        Model model = modelWithTag("");
        // The method is expected to throw because it accesses charAt(0)
        TagUtil.unifiedTag(model);
    }

    @Test(expected = NullPointerException.class)
    public void whenTagIsNull_thenMethodThrowsNullPointerException() {
        Model model = modelWithTag(null);
        TagUtil.unifiedTag(model);
    }
}
