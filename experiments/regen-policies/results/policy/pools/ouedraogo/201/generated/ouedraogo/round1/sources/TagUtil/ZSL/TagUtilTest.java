package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class TagUtilTest {

    /**
     * Helper method to create a Model with the given tag.
     */
    private Model modelWithTag(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    @Test
    public void unifiedTag_lowercasesFirstCharacterWhenUppercase() {
        Model model = modelWithTag("Header");
        String result = TagUtil.unifiedTag(model);
        assertEquals("header", result);
    }

    @Test
    public void unifiedTag_returnsSameStringWhenFirstCharIsAlreadyLowercase() {
        Model model = modelWithTag("footer");
        String result = TagUtil.unifiedTag(model);
        assertEquals("footer", result);
    }

    @Test
    public void unifiedTag_handlesSingleCharacterUppercase() {
        Model model = modelWithTag("A");
        String result = TagUtil.unifiedTag(model);
        assertEquals("a", result);
    }

    @Test
    public void unifiedTag_handlesSingleCharacterLowercase() {
        Model model = modelWithTag("b");
        String result = TagUtil.unifiedTag(model);
        assertEquals("b", result);
    }

    @Test
    public void unifiedTag_preservesRestOfStringAfterFirstChar() {
        Model model = modelWithTag("XMLParser");
        String result = TagUtil.unifiedTag(model);
        // Only the very first character should be lower‑cased; the rest stays unchanged.
        assertEquals("xMLParser", result);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void unifiedTag_throwsExceptionForEmptyTag() {
        Model model = modelWithTag("");
        // This call is expected to throw because tag.charAt(0) is illegal on an empty string.
        TagUtil.unifiedTag(model);
    }

    @Test(expected = NullPointerException.class)
    public void unifiedTag_throwsExceptionForNullTag() {
        Model model = modelWithTag(null);
        // This call is expected to throw a NullPointerException when tag is null.
        TagUtil.unifiedTag(model);
    }
}
