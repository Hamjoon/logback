package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.TokenStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_escape_2_STest {

    @Test
    public void testEscape() {
        // Create a TokenStream instance – the pattern itself is irrelevant for this test.
        TokenStream tokenStream = new TokenStream("dummy-pattern");

        // 1. Normal escaping: characters '{' and '}' should be prefixed with a back‑slash.
        StringBuffer buf1 = new StringBuffer("a{b}c");
        tokenStream.escape("{}" , buf1);
        assertEquals("a\\{b\\}c", buf1.toString());

        // 2. When the escapeChars argument is null the buffer must stay unchanged.
        StringBuffer buf2 = new StringBuffer("noEscapeNeeded");
        tokenStream.escape(null, buf2);
        assertEquals("noEscapeNeeded", buf2.toString());

        // 3. Multiple occurrences of the same character are all escaped.
        StringBuffer buf3 = new StringBuffer("{{}}");
        tokenStream.escape("{}" , buf3);
        assertEquals("\\{\\{\\}\\}", buf3.toString());
    }
}
