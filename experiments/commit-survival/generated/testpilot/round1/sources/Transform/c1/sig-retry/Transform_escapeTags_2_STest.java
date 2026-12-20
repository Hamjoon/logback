package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_STest {

    @Test
    public void testEscapeTags() {
        // Prepare a StringBuffer containing characters that need to be escaped.
        String original = "<a>&b</a>";
        StringBuffer buf = new StringBuffer(original);

        // Call the method under test.
        String escaped = Transform.escapeTags(buf);

        // Verify that the returned string has the expected escaped representation.
        String expected = "&lt;a&gt;&amp;b&lt;/a&gt;";
        assertEquals("The escaped string does not match the expected value.", expected, escaped);

        // Verify that the StringBuffer has been transformed in the same way
        // (Transform.escapeTags mutates the buffer before returning the result).
        assertEquals("The StringBuffer should contain the escaped representation.", expected, buf.toString());
    }
}
