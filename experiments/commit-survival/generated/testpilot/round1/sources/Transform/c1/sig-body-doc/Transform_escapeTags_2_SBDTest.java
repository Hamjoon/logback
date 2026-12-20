package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBDTest {

    @Test
    public void testEscapeTags() {
        // Input contains characters that must be escaped and allowed whitespace/control chars.
        StringBuffer sb = new StringBuffer("a<b>&\"'c>\u0001\t\n\r");
        // Call the method under test.
        String result = Transform.escapeTags(sb);
        // Expected result after escaping:
        //   '<'  -> &lt;
        //   '>'  -> &gt; (both occurrences)
        //   '&'  -> &amp;
        //   '"'  -> &quot;
        //   '\'' -> &#39;
        //   control char \u0001 -> \uFFFD
        //   \t, \n, \r are left unchanged.
        String expected = "a&lt;b&gt;&amp;&quot;&#39;c&gt;\uFFFD\t\n\r";
        // Verify the returned string matches the expectation.
        assertEquals(expected, result);
        // Also verify that the original StringBuffer was mutated accordingly.
        assertEquals(expected, sb.toString());
    }
}
