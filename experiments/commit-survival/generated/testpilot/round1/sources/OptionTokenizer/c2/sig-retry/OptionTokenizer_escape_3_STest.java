package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_escape_3_STest {

    @Test
    public void testEscape() {
        // Prepare a buffer containing characters that need to be escaped.
        StringBuffer buf = new StringBuffer("a{b}c[d]e");

        // Escape both curly braces and square brackets.
        // According to OptionTokenizer.escape implementation, each character
        // present in the escapeChars string should be prefixed with a backslash.
        OptionTokenizer tokenizer = new OptionTokenizer();
        tokenizer.escape("{}[]", buf);

        // Verify that every character listed in escapeChars is correctly escaped.
        // Expected result: a\{b\}c\[d\]e
        assertEquals("a\\{b\\}c\\[d\\]e", buf.toString());

        // Verify that calling escape with a null escapeChars string leaves the buffer unchanged.
        StringBuffer unchanged = new StringBuffer("noEscapeNeeded");
        tokenizer.escape(null, unchanged);
        assertEquals("noEscapeNeeded", unchanged.toString());

        // Verify that calling escape with an empty escapeChars string also leaves the buffer unchanged.
        StringBuffer alsoUnchanged = new StringBuffer("stillNoEscape");
        tokenizer.escape("", alsoUnchanged);
        assertEquals("stillNoEscape", alsoUnchanged.toString());
    }
}
