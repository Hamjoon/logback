package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class TagUtilTest {

    /**
     * Verify that a tag beginning with an uppercase letter is transformed
     * to start with its lowercase counterpart while preserving the rest of the string.
     */
    @Test
    public void testUnifiedTag_UppercaseFirstLetter() {
        Model model = new Model();
        model.setTag("ErrorLog");
        String result = TagUtil.unifiedTag(model);
        assertEquals("errorLog", result);
    }

    /**
     * Verify that a tag already starting with a lowercase letter is returned unchanged.
     */
    @Test
    public void testUnifiedTag_LowercaseFirstLetter() {
        Model model = new Model();
        model.setTag("debugInfo");
        String result = TagUtil.unifiedTag(model);
        assertEquals("debugInfo", result);
    }

    /**
     * Verify that a single‑character uppercase tag is correctly lower‑cased.
     */
    @Test
    public void testUnifiedTag_SingleUppercaseCharacter() {
        Model model = new Model();
        model.setTag("A");
        String result = TagUtil.unifiedTag(model);
        assertEquals("a", result);
    }

    /**
     * Verify that a tag whose first character is not a letter (e.g., a digit)
     * is returned unchanged.
     */
    @Test
    public void testUnifiedTag_NonLetterFirstCharacter() {
        Model model = new Model();
        model.setTag("9config");
        String result = TagUtil.unifiedTag(model);
        assertEquals("9config", result);
    }

    /**
     * An empty tag leads to a StringIndexOutOfBoundsException because
     * {@code charAt(0)} cannot be performed on an empty string.
     */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testUnifiedTag_EmptyTag() {
        Model model = new Model();
        model.setTag("");
        TagUtil.unifiedTag(model);
    }

    /**
     * A {@code null} tag leads to a NullPointerException when the method
     * attempts to call {@code charAt(0)} on a null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testUnifiedTag_NullTag() {
        Model model = new Model();
        model.setTag(null);
        TagUtil.unifiedTag(model);
    }
}
