package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBTest {

    @Test
    public void testEscapeTags() {
        // Input contains characters that must be escaped, allowed whitespace, and disallowed control chars.
        String input = "a&b<c>d\"e'f\t\n\r\u0001\u001F";
        StringBuffer sb = new StringBuffer(input);

        // Call the method under test.
        String result = Transform.escapeTags(sb);

        // Expected result:
        //   &  -> &amp;
        //   <  -> &lt;
        //   >  -> &gt;
        //   "  -> &quot;
        //   '  -> &#39;
        //   \u0001 and \u001F (control chars) -> \uFFFD
        //   Tab, LF, CR remain unchanged.
        String expected = "a&amp;b&lt;c&gt;d&quot;e&#39;f\t\n\r\uFFFD\uFFFD";

        // Verify the returned string.
        assertEquals("Escaped string does not match expected output", expected, result);
        // Verify that the original StringBuffer was mutated to the same escaped value.
        assertEquals("StringBuffer content does not match expected output after escapeTags", expected, sb.toString());
    }
}
