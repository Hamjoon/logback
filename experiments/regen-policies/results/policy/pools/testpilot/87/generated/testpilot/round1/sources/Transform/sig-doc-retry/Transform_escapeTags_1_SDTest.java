package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SDTest {

    @Test
    public void testEscapeTags() {
        // null input should return null – cast to String to avoid overload ambiguity
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged
        assertEquals("", Transform.escapeTags(""));

        // string without any escapable characters should be unchanged
        assertEquals("plain text", Transform.escapeTags("plain text"));

        // typical HTML characters should be escaped
        String input = "a<b>c & d \"quote\"";
        String expected = "a&lt;b&gt;c &amp; d \"quote\"";
        assertEquals(expected, Transform.escapeTags(input));

        // multiple occurrences of each character
        String complex = "<tag> && <another>";
        String complexExpected = "&lt;tag&gt; &amp;&amp; &lt;another&gt;";
        assertEquals(complexExpected, Transform.escapeTags(complex));
    }
}
