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

        // string without unsafe XML characters should be returned unchanged (same instance)
        String safe = "Hello World";
        assertSame(safe, Transform.escapeTags(safe));

        // string containing unsafe XML characters should be escaped
        String raw = "<test>value</test>";
        String escaped = Transform.escapeTags(raw);
        assertEquals("&lt;test&gt;value&lt;/test&gt;", escaped);
        // a new String instance should be created for escaped output
        assertNotSame(raw, escaped);
    }
}
