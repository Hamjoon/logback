package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBDTest {

    @Test
    public void testEscapeTags() {
        // Input contains characters that must be escaped and allowed control characters.
        String input = "a<b>&\"'c\t\n\r\u0001\u0000";
        StringBuffer buf = new StringBuffer(input);

        // Call the method under test.
        String result = Transform.escapeTags(buf);

        // Expected transformation:
        // '<'  -> "&lt;"
        // '>'  -> "&gt;"
        // '&'  -> "&amp;"
        // '"'  -> "&quot;"
        // '\'' -> "&#39;"
        // '\u0001' (control char < 0x20, not tab/lf/cr) -> "\uFFFD"
        // '\u0000' (null char) -> "\uFFFD"
        // Tab, LF, CR are left unchanged.
        String expected = "a&lt;b&gt;&amp;&quot;&#39;c\t\n\r\uFFFD\uFFFD";

        // Verify that the returned string matches the expected value.
        assertEquals("Escaped string does not match expected output", expected, result);

        // Also verify that the original StringBuffer has been mutated accordingly.
        assertEquals("StringBuffer content after escapeTags is incorrect", expected, buf.toString());

        // Ensure the method returns the same object as the mutated buffer's toString().
        assertSame("Method should return the same String instance as buf.toString()", buf.toString(), result);
    }
}
