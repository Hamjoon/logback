package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_STest {

    @Test
    public void testEscapeTags() {
        // Input containing XML‑like tags that should be escaped
        String original = "a<b>c & d</b>e";
        StringBuffer buf = new StringBuffer(original);

        // Call the method under test
        String escaped = Transform.escapeTags(buf);

        // Verify that the tag delimiters and the ampersand are escaped
        assertEquals("a&lt;b&gt;c &amp; d&lt;/b&gt;e", escaped);

        // Ensure the original StringBuffer has not been modified
        assertEquals(original, buf.toString());
    }
}
