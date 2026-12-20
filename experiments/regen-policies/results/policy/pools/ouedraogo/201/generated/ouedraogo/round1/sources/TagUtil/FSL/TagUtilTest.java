package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class TagUtilTest {

    // Helper to create a Model with a given tag
    private Model modelWithTag(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    @Test
    public void unifiedTag_convertsFirstUppercaseLetterToLowercase() {
        Model m = modelWithTag("HelloWorld");
        String result = TagUtil.unifiedTag(m);
        assertEquals("helloWorld", result);
        // original model must stay unchanged
        assertEquals("HelloWorld", m.getTag());
    }

    @Test
    public void unifiedTag_leavesAlreadyLowercaseTagUntouched() {
        Model m = modelWithTag("alreadyLower");
        String result = TagUtil.unifiedTag(m);
        assertEquals("alreadyLower", result);
        assertEquals("alreadyLower", m.getTag());
    }

    @Test
    public void unifiedTag_singleUppercaseCharacter() {
        Model m = modelWithTag("A");
        String result = TagUtil.unifiedTag(m);
        assertEquals("a", result);
        assertEquals("A", m.getTag());
    }

    @Test
    public void unifiedTag_singleLowercaseCharacter() {
        Model m = modelWithTag("z");
        String result = TagUtil.unifiedTag(m);
        assertEquals("z", result);
        assertEquals("z", m.getTag());
    }

    @Test
    public void unifiedTag_tagStartingWithNonLetterIsReturnedUnchanged() {
        Model m = modelWithTag("1tag");
        String result = TagUtil.unifiedTag(m);
        assertEquals("1tag", result);
        assertEquals("1tag", m.getTag());
    }

    @Test
    public void unifiedTag_tagWithUppercaseFirstLetterAndMixedRest() {
        Model m = modelWithTag("XMLParser");
        String result = TagUtil.unifiedTag(m);
        assertEquals("xMLParser", result);
        assertEquals("XMLParser", m.getTag());
    }

    @Test(expected = NullPointerException.class)
    public void unifiedTag_nullTagThrowsNPE() {
        Model m = modelWithTag(null);
        TagUtil.unifiedTag(m);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void unifiedTag_emptyTagThrowsException() {
        Model m = modelWithTag("");
        TagUtil.unifiedTag(m);
    }
}
