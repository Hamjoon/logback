package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_optionEscape_3_STest {

    @Test
    public void testOptionEscape() throws ScanException {
        // TokenStream can be instantiated with any dummy pattern; the pattern itself is irrelevant for optionEscape.
        TokenStream tokenStream = new TokenStream("dummy");

        // 1. Escape curly braces – they should be prefixed with a back‑slash.
        StringBuilder sb1 = new StringBuilder("a{b}c");
        tokenStream.optionEscape("{} ", sb1);
        assertEquals("a\\{b\\}c", sb1.toString());

        // 2. Escape back‑slashes – each back‑slash should become a double back‑slash.
        StringBuilder sb2 = new StringBuilder("path\\to\\file");
        tokenStream.optionEscape("\\", sb2);
        assertEquals("path\\\\to\\\\file", sb2.toString());

        // 3. When no escape characters are supplied the buffer must remain unchanged.
        StringBuilder sb3 = new StringBuilder("nochange");
        tokenStream.optionEscape("", sb3);
        assertEquals("nochange", sb3.toString());
    }
}
