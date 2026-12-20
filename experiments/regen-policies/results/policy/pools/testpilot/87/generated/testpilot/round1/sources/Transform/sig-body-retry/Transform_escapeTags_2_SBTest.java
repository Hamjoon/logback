package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBTest {

    @Test
    public void testEscapeTags() {
        // Input contains characters that must be escaped, allowed control characters,
        // and disallowed control characters (below U+0020 except \t, \n, \r).
        String input = "a&b<c>d\"e'f\t\n\r\u0000\u0001\u001F";
        StringBuffer buf = new StringBuffer(input);

        // Call the method under test
        String result = Transform.escapeTags(buf);

        // Expected transformation:
        // &  -> &amp;
        // <  -> &lt;
        // >  -> &gt;
        // "  -> &quot;
        // '  -> &#39;
        // \t, \n, \r stay unchanged
        // \u0000, \u0001, \u001F become \uFFFD (replacement character)
        String expected = "a&amp;b&lt;c&gt;d&quot;e&#39;f\t\n\r\uFFFD\uFFFD\uFFFD";

        // Verify that the returned string matches the expected value
        assertEquals("Returned string should be correctly escaped", expected, result);

        // Verify that the original StringBuffer has been mutated to the same escaped value
        assertEquals("StringBuffer should be mutated to the escaped string", expected, buf.toString());

        // The method returns a new String instance, not the same object as buf.toString(),
        // so we only check for equality, not identity.
        assertEquals("Returned string should be equal to buf.toString()", buf.toString(), result);
    }
}
