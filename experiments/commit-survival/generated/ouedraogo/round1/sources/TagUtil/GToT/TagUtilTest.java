package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class TagUtilTest {

    /** Helper to create a Model with the given tag. */
    private Model modelWithTag(String tag) {
        Model model = new Model();
        model.setTag(tag);
        return model;
    }

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void unifiedTag_whenFirstCharIsLowercase_returnsSameTag() {
        Model m = modelWithTag("lowercaseTag");
        String result = TagUtil.unifiedTag(m);
        assertEquals("lowercaseTag", result);
    }

    @Test
    public void unifiedTag_whenFirstCharIsUppercase_convertsOnlyFirstChar() {
        Model m = modelWithTag("UpperCaseTag");
        String result = TagUtil.unifiedTag(m);
        assertEquals("upperCaseTag", result);
    }

    @Test
    public void unifiedTag_whenTagIsSingleUppercaseChar_convertsToLowercase() {
        Model m = modelWithTag("A");
        String result = TagUtil.unifiedTag(m);
        assertEquals("a", result);
    }

    @Test
    public void unifiedTag_whenFirstCharIsNonLetter_returnsSameTag() {
        Model m = modelWithTag("1numericTag");
        String result = TagUtil.unifiedTag(m);
        assertEquals("1numericTag", result);
    }

    // -----------------------------------------------------------------
    // Edge‑case and exception tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void unifiedTag_whenTagIsNull_throwsNullPointerException() {
        Model m = modelWithTag(null);
        // The method is expected to throw NPE because it dereferences the tag.
        TagUtil.unifiedTag(m);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void unifiedTag_whenTagIsEmptyString_throwsStringIndexOutOfBoundsException() {
        Model m = modelWithTag("");
        // Accessing charAt(0) on an empty string throws the exception.
        TagUtil.unifiedTag(m);
    }

    @Test
    public void unifiedTag_whenTagContainsUnicodeUppercase_convertsCorrectly() {
        // Unicode uppercase letter (e.g., Greek capital Alpha)
        Model m = modelWithTag("\u0391bc"); // Αbc
        String result = TagUtil.unifiedTag(m);
        // Lowercase alpha is \u03B1
        assertEquals("\u03B1bc", result);
    }

    @Test
    public void unifiedTag_whenTagHasMixedCaseAfterFirstChar_preservesRest() {
        Model m = modelWithTag("TeStInG");
        String result = TagUtil.unifiedTag(m);
        assertEquals("teStInG", result);
    }
}
