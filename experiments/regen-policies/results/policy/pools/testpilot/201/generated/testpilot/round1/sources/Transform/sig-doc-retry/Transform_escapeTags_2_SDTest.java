package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SDTest {

    @Test
    public void testEscapeTags() {
        // case 1: normal string with several tags and an ampersand
        StringBuffer sb1 = new StringBuffer("Hello <b>world</b> & <test>");
        String result1 = Transform.escapeTags(sb1);
        // Transform.escapeTags also escapes '&' to '&amp;'
        assertEquals("Hello &lt;b&gt;world&lt;/b&gt; &amp; &lt;test&gt;", result1);

        // case 2: string without any tags should be unchanged (except for '&' handling)
        StringBuffer sb2 = new StringBuffer("No tags here!");
        String result2 = Transform.escapeTags(sb2);
        assertEquals("No tags here!", result2);

        // case 3: empty buffer should return empty string
        StringBuffer sb3 = new StringBuffer("");
        String result3 = Transform.escapeTags(sb3);
        assertEquals("", result3);
    }
}
