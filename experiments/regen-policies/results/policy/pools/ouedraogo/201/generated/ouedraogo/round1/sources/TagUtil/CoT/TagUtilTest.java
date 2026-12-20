package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class TagUtilTest {

    /** 
     * List of public methods in TagUtil:
     *  - public static String unifiedTag(Model aModel)
     */

    // --------------------------------------------------------------------
    // Basic functionality tests
    // --------------------------------------------------------------------
    @Test
    public void testUnifiedTag_WithLowercaseFirstChar_ShouldReturnUnchanged() {
        Model model = new Model();
        model.setTag("lowerCaseTag");
        String result = TagUtil.unifiedTag(model);
        assertEquals("lowerCaseTag", result);
    }

    @Test
    public void testUnifiedTag_WithUppercaseFirstChar_ShouldReturnLowercasedFirstChar() {
        Model model = new Model();
        model.setTag("UpperCaseTag");
        String result = TagUtil.unifiedTag(model);
        assertEquals("upperCaseTag", result);
    }

    @Test
    public void testUnifiedTag_SingleUppercaseCharacter_ShouldReturnLowercase() {
        Model model = new Model();
        model.setTag("A");
        String result = TagUtil.unifiedTag(model);
        assertEquals("a", result);
    }

    @Test
    public void testUnifiedTag_SingleLowercaseCharacter_ShouldReturnUnchanged() {
        Model model = new Model();
        model.setTag("z");
        String result = TagUtil.unifiedTag(model);
        assertEquals("z", result);
    }

    @Test
    public void testUnifiedTag_NonAlphabeticFirstChar_ShouldReturnUnchanged() {
        Model model = new Model();
        model.setTag("1NumberTag");
        String result = TagUtil.unifiedTag(model);
        assertEquals("1NumberTag", result);
    }

    // --------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // --------------------------------------------------------------------
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testUnifiedTag_EmptyTag_ShouldThrowStringIndexOutOfBoundsException() {
        Model model = new Model();
        model.setTag(""); // empty string
        TagUtil.unifiedTag(model); // should throw
    }

    @Test(expected = NullPointerException.class)
    public void testUnifiedTag_NullTag_ShouldThrowNullPointerException() {
        Model model = new Model();
        model.setTag(null); // null tag
        TagUtil.unifiedTag(model); // should throw
    }

    @Test(expected = NullPointerException.class)
    public void testUnifiedTag_NullModel_ShouldThrowNullPointerException() {
        TagUtil.unifiedTag(null); // passing null model should throw
    }
}
