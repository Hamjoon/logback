package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SBTest {

    @Test
    public void testEscape() {
        // Arrange
        AsIsEscapeUtil util = new AsIsEscapeUtil();
        String escapeChars = "abc";               // value is irrelevant for current implementation
        StringBuffer buf = new StringBuffer("prefix");
        char nextChar = 'Z';
        int pointer = 42;                         // also irrelevant for current implementation

        // Act
        util.escape(escapeChars, buf, nextChar, pointer);

        // Assert
        // Expected result: original content + backslash + the next character
        String expected = "prefix\\Z";
        assertEquals("Buffer should contain the original text followed by an escaped character",
                     expected, buf.toString());

        // Additional sanity check: calling again should append another escaped sequence
        util.escape(escapeChars, buf, 'Y', pointer);
        assertEquals("Buffer should accumulate escaped sequences correctly",
                     "prefix\\Z\\Y", buf.toString());
    }
}
