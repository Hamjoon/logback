package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeString_11_STest {

    @Test
    public void testWriteString() {
        // simple string – no escaping required
        DirectJson dj1 = new DirectJson();
        dj1.writeString("simple");
        assertEquals("\"simple\"", dj1.toString());

        // string containing a double‑quote – must be escaped as \"
        DirectJson dj2 = new DirectJson();
        dj2.writeString("He said \"Hello\"");
        assertEquals("\"He said \\\"Hello\\\"\"", dj2.toString());

        // string containing a backslash – must be escaped as \\
        DirectJson dj3 = new DirectJson();
        dj3.writeString("C:\\path\\to\\file");
        assertEquals("\"C:\\\\path\\\\to\\\\file\"", dj3.toString());

        // string containing control characters (newline, tab) – must be escaped as \n and \t
        DirectJson dj4 = new DirectJson();
        dj4.writeString("Line1\nLine2\tEnd");
        assertEquals("\"Line1\\nLine2\\tEnd\"", dj4.toString());

        // string containing a mix of characters that need escaping
        DirectJson dj5 = new DirectJson();
        dj5.writeString("Quote:\" Backslash:\\ Newline:\n Tab:\t");
        assertEquals("\"Quote:\\\" Backslash:\\\\ Newline:\\n Tab:\\t\"", dj5.toString());
    }
}
