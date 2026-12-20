package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_4_STest {

    @Test
    public void testToString() {
        // The actual Token constants are not accessible in this test environment,
        // so we use the known integer values directly (LITERAL = 0, WORD = 1).
        final int WORD_TYPE = 1;
        final int LITERAL_TYPE = 0;

        // Normal token with a non‑null value
        Token wordToken = new Token(WORD_TYPE, "hello");
        String expectedWord = "Token[" + WORD_TYPE + ",\"hello\"]";
        assertEquals("toString() should format WORD token correctly", expectedWord, wordToken.toString());

        // Token with a null value – the string \"null\" should appear in the output
        Token nullToken = new Token(LITERAL_TYPE, null);
        String expectedNull = "Token[" + LITERAL_TYPE + ",\"null\"]";
        assertEquals("toString() should handle null value gracefully", expectedNull, nullToken.toString());
    }
}
