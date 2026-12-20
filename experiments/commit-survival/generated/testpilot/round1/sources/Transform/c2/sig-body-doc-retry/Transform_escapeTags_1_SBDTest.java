package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SBDTest {

    @Test
    public void testEscapeTags() {
        // null input should return null
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged
        assertEquals("", Transform.escapeTags(""));

        // string without unsafe XML characters should be returned unchanged
        String plain = "Hello world 123";
        assertEquals(plain, Transform.escapeTags(plain));

        // simple tag should be escaped
        assertEquals("&lt;test&gt;", Transform.escapeTags("<test>"));

        // mixed content with tags should have only '<' and '>' escaped
        String mixed = "a<b>c</b>d";
        String mixedExpected = "a&lt;b&gt;c&lt;/b&gt;d";
        assertEquals(mixedExpected, Transform.escapeTags(mixed));
    }
}
