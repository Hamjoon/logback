package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_4_STest {

    @Test
    public void testToString() {
        // Normal token with a non‑null value
        Token wordToken = new Token(Token.WORD, "hello", 0, 5);
        String expectedWord = "Token[" + Token.WORD + ",\"hello\"]";
        assertEquals("toString() should format WORD token correctly", expectedWord, wordToken.toString());

        // Token with a null value – the string "null" should appear in the output
        Token nullToken = new Token(Token.LITERAL, null, 0, 0);
        String expectedNull = "Token[" + Token.LITERAL + ",\"null\"]";
        assertEquals("toString() should handle null value gracefully", expectedNull, nullToken.toString());
    }
}
