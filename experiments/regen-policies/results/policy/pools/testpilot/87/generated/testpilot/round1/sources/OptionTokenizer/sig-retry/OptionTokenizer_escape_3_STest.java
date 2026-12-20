package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_escape_3_STest {

    @Test
    public void testEscape() {
        // Arrange: create an OptionTokenizer with a dummy TokenStream and a buffer containing escaped characters.
        // The TokenStream constructor accepts the pattern to be tokenised; an empty string is sufficient for this test.
        TokenStream dummyStream = new TokenStream("");
        OptionTokenizer tokenizer = new OptionTokenizer(dummyStream);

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
