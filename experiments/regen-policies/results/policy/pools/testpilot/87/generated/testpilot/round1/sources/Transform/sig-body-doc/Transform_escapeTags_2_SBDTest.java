package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;

public class Transform_escapeTags_2_SBDTest {

    @Test
    public void testEscapeTags() {
        // Input contains characters that must be escaped and control characters.
        String original = "Hello <world> & \"quotes\" 'single' \t\n\r\u0001\u0002";
        StringBuffer buf = new StringBuffer(original);

        // Call the method under test.
        String result = Transform.escapeTags(buf);

        // Build the expected output manually.
        //   <  -> &lt;
        //   >  -> &gt;
        //   &  -> &amp;
        //   "  -> &quot;
        //   '  -> &#39;
        //   \u0001 and \u0002 (non‑printable < 0x20, not tab/lf/cr) -> \uFFFD
        //   tab, newline, carriage‑return stay unchanged.
        String expected = "Hello &lt;world&gt; &amp; &quot;quotes&quot; &#39;single&#39; \t\n\r\uFFFD\uFFFD";

        // Verify that the returned string matches the expectation.
        assertEquals("Escaped string does not match expected value", expected, result);

        // Also verify that the StringBuffer itself has been mutated accordingly.
        assertEquals("StringBuffer content after escapeTags differs from expected", expected, buf.toString());
    }
}
