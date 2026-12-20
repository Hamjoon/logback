package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SDTest {

    @Test
    public void testEscapeTags() {
        // 1. Typical string containing HTML‑like tags
        StringBuffer sb1 = new StringBuffer("Hello <b>world</b> & <test>");
        String result1 = Transform.escapeTags(sb1);
        // Verify that '<', '>', and '&' are escaped
        assertEquals("Hello &lt;b&gt;world&lt;/b&gt; &amp; &lt;test&gt;", result1);
        // Ensure the original buffer was not modified
        assertEquals("Hello <b>world</b> & <test>", sb1.toString());

        // 2. Empty buffer – should return an empty string
        StringBuffer sb2 = new StringBuffer();
        String result2 = Transform.escapeTags(sb2);
        assertEquals("", result2);
        assertEquals("", sb2.toString());

        // 3. String without any tags – should be returned unchanged
        StringBuffer sb3 = new StringBuffer("No tags here!");
        String result3 = Transform.escapeTags(sb3);
        assertEquals("No tags here!", result3);
        assertEquals("No tags here!", sb3.toString());
    }
}
