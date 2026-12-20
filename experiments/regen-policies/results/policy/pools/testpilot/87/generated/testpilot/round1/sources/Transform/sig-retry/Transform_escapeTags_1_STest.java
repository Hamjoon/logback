package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_STest {

    @Test
    public void testEscapeTags() {
        // null input should return null
        assertNull(Transform.escapeTags((String) null));

        // empty string should be unchanged
        assertEquals("", Transform.escapeTags(""));

        // string without any angle brackets should be unchanged
        assertEquals("plain text", Transform.escapeTags("plain text"));

        // single opening and closing tag
        assertEquals("Hello &lt;world&gt;", Transform.escapeTags("Hello <world>"));

        // multiple tags in the same string
        assertEquals("a&lt;b&gt;c&lt;d&gt;e", Transform.escapeTags("a<b>c<d>e"));
    }
}
