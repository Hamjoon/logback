package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_escape_3_STest {

    @Test
    public void testEscape() {
        // Arrange: create an OptionTokenizer and a buffer containing escaped characters.
        OptionTokenizer tokenizer = new OptionTokenizer();
        // Escape characters are comma and colon. Backslash before these should be removed.
        String escapeChars = ",:";
        StringBuffer buf = new StringBuffer("a\\,b\\:c\\\\d");

        // Act: invoke the escape method.
        tokenizer.escape(escapeChars, buf);

        // Assert: the backslashes that escape ',' and ':' are removed,
        // and a double backslash is collapsed to a single backslash.
        assertEquals("a,b:c\\d", buf.toString());
    }
}
