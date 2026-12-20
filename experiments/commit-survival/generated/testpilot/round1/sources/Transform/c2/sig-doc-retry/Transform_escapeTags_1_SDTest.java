package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_1_SDTest {

    @Test
    public void testEscapeTags() {
        // null input should be returned as null
        assertNull(Transform.escapeTags((String) null));

        // string without any angle brackets should be unchanged
        String plain = "Hello World!";
        assertEquals(plain, Transform.escapeTags(plain));

        // string containing '<' and '>' should be escaped
        String withTags = "<b>Hello</b> <table><tr><td>Cell</td></tr></table>";
        String expected = "&lt;b&gt;Hello&lt;/b&gt; &lt;table&gt;&lt;tr&gt;&lt;td&gt;Cell&lt;/td&gt;&lt;/tr&gt;&lt;/table&gt;";
        assertEquals(expected, Transform.escapeTags(withTags));

        // mixed content: only the angle brackets are escaped, other characters stay the same
        String mixed = "a<b>c>d<e>f";
        String mixedExpected = "a&lt;b&gt;c&gt;d&lt;e&gt;f";
        assertEquals(mixedExpected, Transform.escapeTags(mixed));
    }
}
