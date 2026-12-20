package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TagUtilTest {

    /** 
     * Helper method to create a Model instance with the given tag.
     */
    private Model modelWithTag(String tag) {
        Model model = new Model();
        model.setTag(tag);
        return model;
    }

    // --------------------------------------------------------------------
    // Basic functionality tests
    // --------------------------------------------------------------------

    @Test
    public void unifiedTag_convertsUppercaseFirstCharToLowercase() {
        Model m = modelWithTag("Info");
        String result = TagUtil.unifiedTag(m);
        assertEquals("info", result);
    }

    @Test
    public void unifiedTag_leavesTagUnchangedWhenFirstCharIsAlreadyLowercase() {
        Model m = modelWithTag("debug");
        String result = TagUtil.unifiedTag(m);
        assertEquals("debug", result);
    }

    @Test
    public void unifiedTag_handlesSingleCharacterUppercaseTag() {
        Model m = modelWithTag("A");
        String result = TagUtil.unifiedTag(m);
        assertEquals("a", result);
    }

    @Test
    public void unifiedTag_handlesMixedCaseTag() {
        Model m = modelWithTag("XMLParser");
        String result = TagUtil.unifiedTag(m);
        assertEquals("xMLParser", result);
    }

    @Test
    public void unifiedTag_leavesNonAlphabeticFirstCharUnchanged() {
        Model m = modelWithTag("1Tag");
        String result = TagUtil.unifiedTag(m);
        assertEquals("1Tag", result);
    }

    // --------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // --------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void unifiedTag_throwsNPEWhenModelIsNull() {
        TagUtil.unifiedTag(null);
    }

    @Test(expected = NullPointerException.class)
    public void unifiedTag_throwsNPEWhenTagIsNull() {
        Model m = modelWithTag(null);
        TagUtil.unifiedTag(m);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void unifiedTag_throwsExceptionWhenTagIsEmpty() {
        Model m = modelWithTag("");
        TagUtil.unifiedTag(m);
    }

    @Test
    public void unifiedTag_handlesUnicodeUppercaseLetter() {
        // Greek capital sigma (U+03A3) -> lowercase sigma (U+03C3)
        Model m = modelWithTag("\u03A3ymbol");
        String result = TagUtil.unifiedTag(m);
        assertEquals("\u03C3ymbol", result);
    }

    @Test
    public void unifiedTag_preservesTagWhenFirstCharIsLowercaseUnicode() {
        // Cyrillic small letter a (U+0430)
        Model m = modelWithTag("\u0430bc");
        String result = TagUtil.unifiedTag(m);
        assertEquals("\u0430bc", result);
    }
}
