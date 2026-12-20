package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBTest {

    @Test
    public void testEscapeTags() {
        // Input contains characters that must be escaped, allowed control characters,
        // and disallowed control characters that should be replaced with the replacement character.
        StringBuffer sb = new StringBuffer("a&b<c>d\"e'f\t\n\r\u0001\u001F");

        // Call the method under test
        String result = Transform.escapeTags(sb);

        // Expected result after escaping
        String expected = "a&amp;b&lt;c&gt;d&quot;e&#39;f\t\n\r\uFFFD\uFFFD";

        // Verify that the returned string matches the expected escaped string
        assertEquals("Escaped string does not match expected output", expected, result);

        // Verify that the original StringBuffer has been mutated to the same escaped value
        assertEquals("StringBuffer content does not match expected output after escapeTags", expected, sb.toString());
    }
}
