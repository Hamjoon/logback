package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class TagUtilTest {

    /**
     * Verify that a tag that already starts with a lower‑case character is returned unchanged.
     */
    @Test
    public void testUnifiedTag_LowerCaseFirstChar() {
        Model model = new Model();
        model.setTag("lowerCaseTag");
        String result = TagUtil.unifiedTag(model);
        assertEquals("lowerCaseTag", result);
    }

    /**
     * Verify that a tag that starts with an upper‑case character is converted
     * to lower‑case only for the first character.
     */
    @Test
    public void testUnifiedTag_UpperCaseFirstChar() {
        Model model = new Model();
        model.setTag("UpperCaseTag");
        String result = TagUtil.unifiedTag(model);
        assertEquals("upperCaseTag", result);
    }

    /**
     * Verify that a tag whose first character is not a letter (e.g., a digit)
     * is returned unchanged.
     */
    @Test
    public void testUnifiedTag_NonAlphaFirstChar() {
        Model model = new Model();
        model.setTag("1numericTag");
        String result = TagUtil.unifiedTag(model);
        assertEquals("1numericTag", result);
    }

    /**
     * The method does not guard against a {@code null} model. Passing {@code null}
     * should therefore throw a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testUnifiedTag_NullModel() {
        TagUtil.unifiedTag(null);
    }

    /**
     * If the model's tag is {@code null}, the call to {@code tag.charAt(0)}
     * will throw a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testUnifiedTag_NullTag() {
        Model model = new Model();
        model.setTag(null);
        TagUtil.unifiedTag(model);
    }

    /**
     * An empty tag string causes {@code tag.charAt(0)} to throw a
     * {@link StringIndexOutOfBoundsException}.
     */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testUnifiedTag_EmptyTag() {
        Model model = new Model();
        model.setTag("");
        TagUtil.unifiedTag(model);
    }

    /**
     * Ensure that the original model is not mutated by {@code unifiedTag}.
     */
    @Test
    public void testUnifiedTag_DoesNotMutateModel() {
        Model model = new Model();
        model.setTag("MixedCase");
        String before = model.getTag();
        TagUtil.unifiedTag(model);
        assertEquals("Model tag should remain unchanged", before, model.getTag());
    }
}
