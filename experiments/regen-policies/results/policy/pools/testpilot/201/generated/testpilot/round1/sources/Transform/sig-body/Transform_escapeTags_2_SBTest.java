package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBTest {

    @Test
    public void testEscapeTags() {
        // Build a StringBuffer containing characters that need escaping,
        // allowed whitespace control characters, and disallowed control characters.
        StringBuilder sb = new StringBuilder();
        sb.append("a&b<c>d\"e'f");   // characters that must be escaped
        sb.append('\t');             // allowed tab
        sb.append('\n');             // allowed newline
        sb.append('\r');             // allowed carriage return
        sb.append('\u0001');         // disallowed control char -> replacement char
        sb.append('\u0002');         // another disallowed control char

        StringBuffer buf = new StringBuffer(sb);
        // Call the method under test
        String result = Transform.escapeTags(buf);

        // Expected transformation:
        // &  -> &amp;
        // <  -> &lt;
        // >  -> &gt;
        // "  -> &quot;
        // '  -> &#39;
        // \u0001 and \u0002 -> \uFFFD (object replacement character)
        // \t, \n, \r remain unchanged
        String expected = "a&amp;b&lt;c&gt;d&quot;e&#39;f"
                        + "\t\n\r"
                        + "\uFFFD\uFFFD";

        // Verify that the returned string matches the expected value
        assertEquals("The escaped string does not match the expected output.", expected, result);

        // Also verify that the original StringBuffer has been mutated accordingly
        assertEquals("The StringBuffer content after escaping does not match the expected output.", expected, buf.toString());
    }
}
