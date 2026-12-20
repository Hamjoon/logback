package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.TokenStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_escape_2_STest {

    @Test
    public void testEscape() {
        // Create a TokenStream instance (the pattern itself is irrelevant for this test)
        TokenStream tokenStream = new TokenStream("dummy");

        // 1. Normal escaping – each character present in escapeChars must be prefixed with a back‑slash
        StringBuffer buf1 = new StringBuffer("cabcabx");
        tokenStream.escape("ab", buf1);
        // Expected: every 'a' and 'b' is escaped
        assertEquals("c\\a\\bc\\a\\bx", buf1.toString());

        // 2. Null escapeChars – the buffer must remain unchanged
        StringBuffer buf2 = new StringBuffer("hello");
        tokenStream.escape(null, buf2);
        assertEquals("hello", buf2.toString());

        // 3. Escaping a back‑slash itself – ensure that the method correctly doubles back‑slashes
        StringBuffer buf3 = new StringBuffer("a\\b");
        tokenStream.escape("\\", buf3);
        assertEquals("a\\\\b", buf3.toString());
    }
}
