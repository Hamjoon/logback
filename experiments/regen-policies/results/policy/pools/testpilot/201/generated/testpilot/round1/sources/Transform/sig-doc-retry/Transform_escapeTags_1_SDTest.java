package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SDTest {

    @Test
    public void testEscapeTags() {
        // null input should be returned as null (cast to String to avoid overload ambiguity)
        assertNull(Transform.escapeTags((String) null));

        // empty string should stay empty
        assertEquals("", Transform.escapeTags(""));

        // string without any tags must be unchanged
        assertEquals("plain text", Transform.escapeTags("plain text"));

        // simple HTML tags must be escaped
        assertEquals("&lt;b&gt;bold&lt;/b&gt;", Transform.escapeTags("<b>bold</b>"));

        // mixed content with multiple tags
        assertEquals("a &lt; b &gt; c &lt;div&gt;d&lt;/div&gt;",
                Transform.escapeTags("a < b > c <div>d</div>"));
    }
}
