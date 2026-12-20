package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SBTest {

    @Test
    public void testEscapeTags() {
        // null input should return null – cast to String to avoid overload ambiguity
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged (same instance)
        String empty = "";
        assertSame(empty, Transform.escapeTags(empty));

        // a string without unsafe XML characters should be returned unchanged (same instance)
        String safe = "Hello World";
        assertSame(safe, Transform.escapeTags(safe));

        // a string containing unsafe XML characters should be escaped correctly
        String input = "a<b>&c\"d'e";
        // Expected escaping: '<' -> &lt;, '>' -> &gt;, '&' -> &amp;
        // Quotes are not escaped by Transform.escapeTags
        String expected = "a&lt;b&gt;&amp;c\"d'e";
        assertEquals(expected, Transform.escapeTags(input));
    }
}
