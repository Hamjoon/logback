package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.TokenStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_escape_2_STest {

    @Test
    public void testEscape() {
        // TokenStream requires a pattern; an empty pattern is sufficient for this test.
        TokenStream ts = new TokenStream("");

        // 1. Normal escaping: backslash and percent should be escaped with a preceding backslash.
        StringBuffer sb = new StringBuffer("a\\b%cd");
        ts.escape("%\\", sb);
        // Expected result: a\\b\%cd  (i.e. two backslashes before 'b' and one before '%')
        assertEquals("a\\\\b\\%cd", sb.toString());

        // 2. Null escapeChars – the buffer must remain unchanged.
        StringBuffer sbNull = new StringBuffer("unchanged");
        ts.escape(null, sbNull);
        assertEquals("unchanged", sbNull.toString());

        // 3. Empty escapeChars – the buffer must also remain unchanged.
        StringBuffer sbEmpty = new StringBuffer("stillSame");
        ts.escape("", sbEmpty);
        assertEquals("stillSame", sbEmpty.toString());
    }
}
