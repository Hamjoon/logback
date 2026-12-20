package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TagUtilTest {

    /**
     * Helper method to create a {@link Model} with the given tag.
     */
    private Model modelWithTag(String tag) {
        Model m = new Model();
        m.setTag(tag);
        return m;
    }

    @Test
    public void unifiedTag_convertsFirstUppercaseLetterToLowercase() {
        Model model = modelWithTag("Info");
        String result = TagUtil.unifiedTag(model);
        assertEquals("info", result);
        // ensure only the first character is changed
        assertEquals("info", result);
    }

    @Test
    public void unifiedTag_singleUppercaseCharacter() {
        Model model = modelWithTag("A");
        String result = TagUtil.unifiedTag(model);
        assertEquals("a", result);
    }

    @Test
    public void unifiedTag_multipleUppercaseLettersOnlyFirstIsLowercased() {
        Model model = modelWithTag("XMLParser");
        String result = TagUtil.unifiedTag(model);
        assertEquals("xMLParser", result);
    }

    @Test
    public void unifiedTag_whenFirstCharIsAlreadyLowercase_returnsSameStringInstance() {
        Model model = modelWithTag("debug");
        String originalTag = model.getTag();
        String result = TagUtil.unifiedTag(model);
        // The method should return the original string unchanged
        assertSame("Result should be the same instance as the original tag", originalTag, result);
    }

    @Test
    public void unifiedTag_nonAlphabeticFirstChar_returnsUnchangedString() {
        Model model = modelWithTag("1Tag");
        String original = model.getTag();
        String result = TagUtil.unifiedTag(model);
        assertSame("Non‑alphabetic first character should leave the string unchanged", original, result);
    }

    @Test
    public void unifiedTag_emptyString_throwsStringIndexOutOfBoundsException() {
        Model model = modelWithTag("");
        try {
            TagUtil.unifiedTag(model);
            fail("Expected StringIndexOutOfBoundsException for empty tag");
        } catch (StringIndexOutOfBoundsException e) {
            // expected exception
            assertThat(e.getMessage(), containsString("String index out of range"));
        }
    }

    @Test
    public void unifiedTag_nullTag_throwsNullPointerException() {
        Model model = modelWithTag(null);
        try {
            TagUtil.unifiedTag(model);
            fail("Expected NullPointerException for null tag");
        } catch (NullPointerException e) {
            // expected exception
            // No additional assertions needed
        }
    }
}
