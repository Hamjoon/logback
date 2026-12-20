package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_STest {

    @Test
    public void testEscapeTags() {
        // null input should return null (cast to String to avoid overload ambiguity)
        assertNull(Transform.escapeTags((String) null));

        // empty string should be unchanged
        assertEquals("", Transform.escapeTags(""));

        // string without any angle brackets should be unchanged
        assertEquals("plain text", Transform.escapeTags("plain text"));

        // single opening tag
        assertEquals("&lt;tag", Transform.escapeTags("<tag"));

        // single closing tag
        assertEquals("tag&gt;", Transform.escapeTags("tag>"));

        // both opening and closing tags
        assertEquals("&lt;tag&gt;", Transform.escapeTags("<tag>"));

        // mixed content
        assertEquals("a&lt;b&gt;c", Transform.escapeTags("a<b>c"));

        // multiple tags in one string
        assertEquals("&lt;div&gt;Hello &lt;span&gt;World&lt;/span&gt;&lt;/div&gt;",
                Transform.escapeTags("<div>Hello <span>World</span></div>"));
    }
}
