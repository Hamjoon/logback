package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_escape_2_STest {

    @Test
    public void testEscape() {
        // TokenStream instance (pattern must be non‑empty)
        TokenStream ts = new TokenStream("dummy");

        // Build a string that contains normal characters and every supported escape code
        //   \n  -> line separator
        //   \t  -> tab
        //   \r  -> carriage return
        //   \\  -> backslash
        //   \'  -> single quote
        //   \"  -> double quote
        //   \f  -> form feed
        //   \b  -> backspace
        //   \u0041 -> Unicode character 'A'
        //   z   -> an unknown escape (should be copied as‑is)
        String escapeChars = "abc\\n\\t\\r\\\\\\'\\\"\\f\\b\\u0041z";

        StringBuffer buf = new StringBuffer();
        ts.escape(escapeChars, buf);

        // Build the expected result step by step
        StringBuilder expected = new StringBuilder();
        expected.append("abc");
        expected.append(CoreConstants.LINE_SEPARATOR); // \n
        expected.append('\t');                         // \t
        expected.append('\r');                         // \r
        expected.append('\\');                         // backslash
        expected.append('\'');                         // single quote
        expected.append('\"');                         // double quote
        expected.append('\f');                         // form feed
        expected.append('\b');                         // backspace
        expected.append('A');                          // \u0041
        expected.append('z');                          // unknown escape copied

        assertEquals(expected.toString(), buf.toString());
    }
}
