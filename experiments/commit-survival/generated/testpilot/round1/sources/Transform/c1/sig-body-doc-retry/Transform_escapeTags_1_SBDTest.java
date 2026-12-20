package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SBDTest {

    @Test
    public void testEscapeTags() {
        // null input should be returned unchanged (null)
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged (same instance)
        String empty = "";
        assertSame(empty, Transform.escapeTags(empty));

        // string without any unsafe XML characters should be returned unchanged (same instance)
        String safe = "Hello World 123";
        assertSame(safe, Transform.escapeTags(safe));

        // simple tag escaping
        assertEquals("&lt;b&gt;", Transform.escapeTags("<b>"));

        // multiple different unsafe characters in one string
        String mixed = "a<b&c>'d\"";
        String expected = "a&lt;b&amp;c&gt;&apos;d&quot;";
        assertEquals(expected, Transform.escapeTags(mixed));

        // string that already contains escaped entities should not be double‑escaped
        String alreadyEscaped = "&lt;already&gt;";
        assertEquals(alreadyEscaped, Transform.escapeTags(alreadyEscaped));
    }
}
