package ch.qos.logback.core.model.util;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class TagUtilTest {

    /**
     * Verify that a tag beginning with an upper‑case letter is converted
     * to the same string with the first character lower‑cased.
     */
    @Test
    public void unifiedTag_convertsFirstUpperCaseLetter() {
        Model m = new Model();
        m.setTag("FooBar");
        String result = TagUtil.unifiedTag(m);
        assertEquals("fooBar", result);
        // original model must stay unchanged
        assertEquals("FooBar", m.getTag());
    }

    /**
     * Verify that a tag that already starts with a lower‑case letter is returned unchanged.
     */
    @Test
    public void unifiedTag_keepsAlreadyLowerCase() {
        Model m = new Model();
        m.setTag("fooBar");
        String result = TagUtil.unifiedTag(m);
        assertEquals("fooBar", result);
    }

    /**
     * Verify that a single‑character upper‑case tag is lower‑cased.
     */
    @Test
    public void unifiedTag_singleUpperCaseCharacter() {
        Model m = new Model();
        m.setTag("Z");
        String result = TagUtil.unifiedTag(m);
        assertEquals("z", result);
    }

    /**
     * Verify that a single‑character lower‑case tag is unchanged.
     */
    @Test
    public void unifiedTag_singleLowerCaseCharacter() {
        Model m = new Model();
        m.setTag("z");
        String result = TagUtil.unifiedTag(m);
        assertEquals("z", result);
    }

    /**
     * Verify that a tag whose first character is not a letter is returned unchanged.
     */
    @Test
    public void unifiedTag_nonLetterFirstChar() {
        Model m = new Model();
        m.setTag("1Tag");
        String result = TagUtil.unifiedTag(m);
        assertEquals("1Tag", result);
    }

    /**
     * Verify that an empty tag causes a StringIndexOutOfBoundsException,
     * because the implementation unconditionally accesses charAt(0).
     */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void unifiedTag_emptyStringThrows() {
        Model m = new Model();
        m.setTag("");
        TagUtil.unifiedTag(m);
    }

    /**
     * Verify that a {@code null} tag causes a NullPointerException,
     * because the implementation dereferences the result of {@code getTag()}.
     */
    @Test(expected = NullPointerException.class)
    public void unifiedTag_nullTagThrows() {
        Model m = new Model();
        m.setTag(null);
        TagUtil.unifiedTag(m);
    }

    /**
     * Verify that the method does not modify the supplied {@link Model}
     * even when the returned string is different.
     */
    @Test
    public void unifiedTag_doesNotMutateModel() {
        Model m = new Model();
        m.setTag("UpperCase");
        String before = m.getTag();
        TagUtil.unifiedTag(m);
        // model's tag must still be the original value
        assertEquals(before, m.getTag());
    }
}
