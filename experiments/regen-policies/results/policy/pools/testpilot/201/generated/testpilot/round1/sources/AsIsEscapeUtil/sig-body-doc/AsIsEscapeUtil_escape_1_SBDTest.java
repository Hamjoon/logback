package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsIsEscapeUtil_escape_1_SBDTest {

    @Test
    public void testEscape() {
        // Arrange
        AsIsEscapeUtil util = new AsIsEscapeUtil();

        // Scenario 1: non‑empty buffer
        StringBuffer buf1 = new StringBuffer("prefix");
        char nextChar1 = 'X';
        int pointer1 = 10; // arbitrary, not used by the implementation
        String escapeChars1 = "anyEscapeChars";

        // Act
        util.escape(escapeChars1, buf1, nextChar1, pointer1);

        // Assert
        assertEquals("prefix\\X", buf1.toString());

        // Scenario 2: empty buffer, different next character
        StringBuffer buf2 = new StringBuffer();
        char nextChar2 = 'Y';
        int pointer2 = -1; // arbitrary, not used
        String escapeChars2 = ""; // empty escapeChars should not affect outcome

        util.escape(escapeChars2, buf2, nextChar2, pointer2);
        assertEquals("\\Y", buf2.toString());

        // Scenario 3: verify that the method does not modify escapeChars or pointer
        // (they are not part of the output, but we ensure no exception is thrown)
        try {
            util.escape(null, new StringBuffer(), 'Z', 0);
        } catch (Exception e) {
            fail("Method should handle null escapeChars without throwing, but threw: " + e);
        }
    }
}
