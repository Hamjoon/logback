package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SBTest {

    @Test
    public void testEscapeTags() {
        // null input should be returned as null
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged
        assertEquals("", Transform.escapeTags(""));

        // string without any unsafe XML characters should be returned unchanged
        String plain = "Hello World 123";
        assertSame("String without unsafe chars must be returned unchanged",
                plain, Transform.escapeTags(plain));

        // single unsafe characters
        assertEquals("&lt;", Transform.escapeTags("<"));
        assertEquals("&gt;", Transform.escapeTags(">"));
        assertEquals("&amp;", Transform.escapeTags("&"));

        // mixed content
        String mixed = "<tag>value & more</tag>";
        String expectedMixed = "&lt;tag&gt;value &amp; more&lt;/tag&gt;";
        assertEquals(expectedMixed, Transform.escapeTags(mixed));

        // multiple occurrences of the same unsafe character
        String repeated = "&&<<>>";
        String expectedRepeated = "&amp;&amp;&lt;&lt;&gt;&gt;";
        assertEquals(expectedRepeated, Transform.escapeTags(repeated));
    }
}
