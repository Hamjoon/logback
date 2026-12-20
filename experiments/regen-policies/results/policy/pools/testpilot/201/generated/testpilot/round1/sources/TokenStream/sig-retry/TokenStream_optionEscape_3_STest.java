package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_optionEscape_3_STest {

    @Test
    public void testOptionEscape() {
        // TokenStream requires a non‑empty pattern string; use a dummy value.
        TokenStream tokenStream = new TokenStream("dummy");

        // 1. Escape characters that should be un‑escaped: '{' and '}'
        StringBuffer buf1 = new StringBuffer("\\{hello\\} world \\x");
        tokenStream.optionEscape("{}", buf1);
        // The backslashes before '{' and '}' must be removed, others stay untouched.
        assertEquals("{hello} world \\x", buf1.toString());

        // 2. When the escape set is empty, the buffer must stay unchanged.
        StringBuffer buf2 = new StringBuffer("\\{no\\}change");
        tokenStream.optionEscape("", buf2);
        assertEquals("\\{no\\}change", buf2.toString());

        // 3. Escaping a backslash itself – the method should turn a double backslash into a single one.
        //    (Logback treats '\\' as an escaped backslash when '\\' is part of the escape set.)
        StringBuffer buf3 = new StringBuffer("\\\\path\\\\to\\\\file");
        tokenStream.optionEscape("\\", buf3);
        assertEquals("\\path\\to\\file", buf3.toString());
    }
}
