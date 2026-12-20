package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_STest {

    @Test
    public void testGetType() {
        // Token with type LITERAL
        Token literalToken = new Token(Token.LITERAL, "some literal");
        assertEquals("Token type should be LITERAL", Token.LITERAL, literalToken.getType());

        // Token with type WORD
        Token wordToken = new Token(Token.WORD, "word");
        assertEquals("Token type should be WORD", Token.WORD, wordToken.getType());

        // Token with type EOF (end‑of‑file)
        Token eofToken = new Token(Token.EOF, null);
        assertEquals("Token type should be EOF", Token.EOF, eofToken.getType());
    }
}
