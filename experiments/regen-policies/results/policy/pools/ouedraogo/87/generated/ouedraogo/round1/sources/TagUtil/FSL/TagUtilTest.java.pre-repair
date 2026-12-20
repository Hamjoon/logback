package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class TagUtilTest {

    /**
     * Verify that a tag starting with an uppercase letter is converted
     * to the same string with the first character lower‑cased.
     */
    @Test
    public void testUnifiedTag_UppercaseFirstChar() {
        Model model = new Model();
        model.setTag("FooBar");
        String result = TagUtil.unifiedTag(model);
        assertEquals("fooBar", result);
        // original model must stay unchanged
        assertEquals("FooBar", model.getTag());
    }

    /**
     * Verify that a tag whose first character is already lower‑case
     * is returned unchanged.
     */
    @Test
    public void testUnifiedTag_LowercaseFirstChar() {
        Model model = new Model();
        model.setTag("fooBar");
        String result = TagUtil.unifiedTag(model);
        assertEquals("fooBar", result);
    }

    /**
     * Verify that a tag whose first character is not a letter
     * (digit, symbol, etc.) is returned unchanged.
     */
    @Test
    public void testUnifiedTag_NonLetterFirstChar() {
        Model model = new Model();

        model.setTag("1stTag");
        assertEquals("1stTag", TagUtil.unifiedTag(model));

        model.setTag("-dashTag");
        assertEquals("-dashTag", TagUtil.unifiedTag(model));

        model.setTag("_underscore");
        assertEquals("_underscore", TagUtil.unifiedTag(model));
    }

    /**
     * Verify that only the first character is transformed; later
     * characters keep their original case.
     */
    @Test
    public void testUnifiedTag_MixedCaseRestOfString() {
        Model model = new Model();
        model.setTag("XMLParser");
        // Only the leading 'X' becomes 'x', the rest stays as is.
        assertEquals("xMLParser", TagUtil.unifiedTag(model));
    }

    /**
     * Verify that Unicode uppercase characters are handled correctly.
     */
    @Test
    public void testUnifiedTag_UnicodeUppercase() {
        Model model = new Model();
        // 'Ä' (U+00C4) is uppercase, its lowercase is 'ä' (U+00E4)
        model.setTag("Ärger");
        assertEquals("ärger", TagUtil.unifiedTag(model));
    }

    /**
     * The implementation does not guard against a {@code null} tag.
     * Expect a {@link NullPointerException} when the model returns null.
     */
    @Test(expected = NullPointerException.class)
    public void testUnifiedTag_NullTag() {
        Model model = new Model();
        model.setTag(null);
        TagUtil.unifiedTag(model);
    }

    /**
     * The implementation does not guard against an empty string.
     * Expect a {@link StringIndexOutOfBoundsException} when the tag is empty.
     */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testUnifiedTag_EmptyTag() {
        Model model = new Model();
        model.setTag("");
        TagUtil.unifiedTag(model);
    }

    /**
     * Ensure that calling the method repeatedly with the same model
     * always produces the same result (method is pure).
     */
    @Test
    public void testUnifiedTag_Idempotence() {
        Model model = new Model();
        model.setTag("Repeated");
        String first = TagUtil.unifiedTag(model);
        String second = TagUtil.unifiedTag(model);
        assertEquals(first, second);
        assertEquals("repeated", first);
    }
}
