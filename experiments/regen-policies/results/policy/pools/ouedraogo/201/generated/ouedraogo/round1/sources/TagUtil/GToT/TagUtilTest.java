package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TagUtilTest {

    /**
     * Extracted public methods from TagUtil:
     *   - public static String unifiedTag(Model aModel)
     */

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void unifiedTag_convertsUppercaseFirstChar() {
        Model model = new Model();
        model.setTag("ErrorMessage");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("errorMessage"));
    }

    @Test
    public void unifiedTag_leavesLowercaseFirstCharUnchanged() {
        Model model = new Model();
        model.setTag("warningMessage");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("warningMessage"));
    }

    @Test
    public void unifiedTag_singleUppercaseChar_isLowercased() {
        Model model = new Model();
        model.setTag("A");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("a"));
    }

    @Test
    public void unifiedTag_singleLowercaseChar_isUnchanged() {
        Model model = new Model();
        model.setTag("b");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("b"));
    }

    @Test
    public void unifiedTag_nonLetterFirstChar_isReturnedAsIs() {
        Model model = new Model();
        model.setTag("1stPlace");
        String result = TagUtil.unifiedTag(model);
        // Character.isUpperCase('1') is false, so the tag should remain unchanged
        assertThat(result, is("1stPlace"));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void unifiedTag_nullModel_throwsNullPointerException() {
        TagUtil.unifiedTag(null);
    }

    @Test(expected = NullPointerException.class)
    public void unifiedTag_nullTag_throwsNullPointerException() {
        Model model = new Model();
        model.setTag(null);
        TagUtil.unifiedTag(model);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void unifiedTag_emptyTag_throwsStringIndexOutOfBoundsException() {
        Model model = new Model();
        model.setTag("");
        TagUtil.unifiedTag(model);
    }

    @Test
    public void unifiedTag_firstCharIsUppercaseButRestIsEmpty() {
        Model model = new Model();
        model.setTag("Z");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("z"));
    }

    @Test
    public void unifiedTag_firstCharIsLowercaseButRestIsEmpty() {
        Model model = new Model();
        model.setTag("z");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("z"));
    }
}
