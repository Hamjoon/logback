package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBDTest {

    @Test
    public void testEscapeTags() {
        // Input contains characters that must be escaped, allowed whitespace,
        // and a control character that should be replaced with the Unicode replacement character.
        String input = "a<b>&c\"d'e\n\t\r\u0001";
        StringBuffer buf = new StringBuffer(input);

        // Call the method under test
        String result = Transform.escapeTags(buf);

        // Expected transformation:
        // '<'  -> "&lt;"
        // '>'  -> "&gt;"
        // '&'  -> "&amp;"
        // '"'  -> "&quot;"
        // '\'' -> "&#39;"
        // '\u0001' (control char) -> "\uFFFD"
        // '\n', '\t', '\r' remain unchanged
        String expected = "a&lt;b&gt;&amp;c&quot;d&#39;e\n\t\r\uFFFD";

        // Verify the returned string matches the expectation
        assertEquals("Returned string should be correctly escaped", expected, result);

        // Verify that the original StringBuffer has been mutated accordingly
        assertEquals("StringBuffer should be mutated to the escaped value", expected, buf.toString());
    }
}
