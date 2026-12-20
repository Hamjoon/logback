package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class TagUtilTest {

    /**
     * Verify that a tag whose first character is uppercase is converted to
     * lower‑case while the remainder of the string stays unchanged.
     */
    @Test
    public void testUnifiedTagWithUppercaseFirstLetter() {
        Model model = new Model();
        model.setTag("HelloWorld");
        String unified = TagUtil.unifiedTag(model);
        assertEquals("helloWorld", unified);
        // original model must stay unchanged
        assertEquals("HelloWorld", model.getTag());
    }

    /**
     * When the first character is already lower‑case the method should return
     * the original string unchanged.
     */
    @Test
    public void testUnifiedTagWithLowercaseFirstLetter() {
        Model model = new Model();
        model.setTag("goodMorning");
        String unified = TagUtil.unifiedTag(model);
        assertEquals("goodMorning", unified);
    }

    /**
     * A single‑character tag that is uppercase should be converted to its
     * lower‑case counterpart.
     */
    @Test
    public void testUnifiedTagWithSingleUppercaseLetter() {
        Model model = new Model();
        model.setTag("A");
        String unified = TagUtil.unifiedTag(model);
        assertEquals("a", unified);
    }

    /**
     * Tags that start with a non‑letter (digit, punctuation, etc.) are not
     * considered upper‑case; the method must return them unchanged.
     */
    @Test
    public void testUnifiedTagWithNonLetterFirstChar() {
        Model model = new Model();
        model.setTag("#Tag123");
        String unified = TagUtil.unifiedTag(model);
        assertEquals("#Tag123", unified);
    }

    /**
     * If the model's tag is {@code null}, {@code unifiedTag} will try to call
     * {@code charAt(0)} on a {@code null} reference and therefore throw a
     * {@link NullPointerException}. The test asserts that this exception is
     * indeed raised.
     */
    @Test(expected = NullPointerException.class)
    public void testUnifiedTagWithNullTag() {
        Model model = new Model();
        model.setTag(null);
        TagUtil.unifiedTag(model);
    }

    /**
     * An empty string as a tag leads to an attempt to access {@code charAt(0)},
     * which results in a {@link StringIndexOutOfBoundsException}. The test
     * confirms this behaviour.
     */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testUnifiedTagWithEmptyTag() {
        Model model = new Model();
        model.setTag("");
        TagUtil.unifiedTag(model);
    }

    /**
     * Ensure that calling {@code unifiedTag} does **not** mutate the original
     * model's tag value.
     */
    @Test
    public void testModelTagUnchangedAfterUnifiedTag() {
        Model model = new Model();
        String originalTag = "OriginalTag";
        model.setTag(originalTag);
        String result = TagUtil.unifiedTag(model);
        // result may be transformed, but the model itself stays the same
        assertEquals("originalTag", result);
        assertSame(originalTag, model.getTag());
    }
}
