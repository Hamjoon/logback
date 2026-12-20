package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TagUtilTest {

    /**
     * Helper method to create a Model with the given tag.
     */
    private Model modelWithTag(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    // -----------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------

    @Test
    public void unifiedTag_returnsSameWhenFirstCharIsLowercase() {
        Model model = modelWithTag("lowerCaseTag");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("lowerCaseTag"));
    }

    @Test
    public void unifiedTag_convertsFirstUppercaseCharToLowercase() {
        Model model = modelWithTag("UpperCaseTag");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("upperCaseTag"));
    }

    @Test
    public void unifiedTag_handlesSingleUppercaseCharacter() {
        Model model = modelWithTag("A");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("a"));
    }

    @Test
    public void unifiedTag_leavesNonLetterFirstCharUnchanged() {
        Model model = modelWithTag("1numeric");
        String result = TagUtil.unifiedTag(model);
        assertThat(result, is("1numeric"));
    }

    // -----------------------------------------------------------------
    // Edge‑case / exception tests
    // -----------------------------------------------------------------

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void unifiedTag_throwsWhenTagIsEmpty() {
        Model model = modelWithTag("");
        TagUtil.unifiedTag(model); // should throw
    }

    @Test(expected = NullPointerException.class)
    public void unifiedTag_throwsWhenTagIsNull() {
        Model model = modelWithTag(null);
        TagUtil.unifiedTag(model); // should throw
    }

    @Test(expected = NullPointerException.class)
    public void unifiedTag_throwsWhenModelIsNull() {
        TagUtil.unifiedTag(null); // should throw
    }

    // -----------------------------------------------------------------
    // Additional sanity checks
    // -----------------------------------------------------------------

    @Test
    public void unifiedTag_isIdempotentAfterConversion() {
        Model model = modelWithTag("MixedCaseTag");
        String firstPass = TagUtil.unifiedTag(model);
        // second pass should not change the already‑lowercased first character
        Model secondModel = modelWithTag(firstPass);
        String secondPass = TagUtil.unifiedTag(secondModel);
        assertThat(secondPass, is(firstPass));
    }
}
