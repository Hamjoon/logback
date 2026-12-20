package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SBTest {

    @Test
    public void testEscapeTags() {
        // null input should return null
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged (same instance)
        String empty = "";
        assertSame(empty, Transform.escapeTags(empty));

        // a string without unsafe XML characters should be returned unchanged (same instance)
        String safe = "Hello World 123";
        assertSame(safe, Transform.escapeTags(safe));

        // a string containing unsafe XML characters should be escaped
        String input = "a<b>&c\"d'";
        String escaped = Transform.escapeTags(input);

        // the result must be a new String instance
        assertNotSame(input, escaped);

        // only '<', '>', '&' are escaped by Transform.escapeTags
        String expected = "a&lt;b&gt;&amp;c\"d'";
        assertEquals(expected, escaped);
    }
}
