package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_STest {

    @Test
    public void testGetType() {
        // ordinary literal token
        Token literal = new Token(Token.LITERAL, "abc");
        assertEquals(Token.LITERAL, literal.getType());

        // left parenthesis token
        Token leftParen = new Token(Token.LEFT_PARENTHESIS, "(");
        assertEquals(Token.LEFT_PARENTHESIS, leftParen.getType());

        // end‑of‑file token (special negative value)
        Token eof = new Token(Token.EOF, null);
        assertEquals(Token.EOF, eof.getType());
    }
}
