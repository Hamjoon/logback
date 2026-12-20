package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SDTest {

    @Test
    public void testEscapeTags() {
        // 1. String containing HTML‑like tags and an ampersand
        StringBuffer sb1 = new StringBuffer("Hello <b>world</b> & <test>");
        String result1 = Transform.escapeTags(sb1);
        assertEquals("Hello &lt;b&gt;world&lt;/b&gt; &amp; &lt;test&gt;", result1);

        // 2. String without any angle brackets should be unchanged
        StringBuffer sb2 = new StringBuffer("No tags here");
        String result2 = Transform.escapeTags(sb2);
        assertEquals("No tags here", result2);

        // 3. String consisting only of angle brackets
        StringBuffer sb3 = new StringBuffer("<><>");
        String result3 = Transform.escapeTags(sb3);
        assertEquals("&lt;&gt;&lt;&gt;", result3);

        // 4. Empty StringBuffer
        StringBuffer sb4 = new StringBuffer();
        String result4 = Transform.escapeTags(sb4);
        assertEquals("", result4);
    }
}
