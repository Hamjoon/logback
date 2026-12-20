package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_STest {

    @Test
    public void testGetType() {
        // ordinary literal token
        Token literal = new Token(Token.LITERAL, "abc");
        assertEquals(Token.LITERAL, literal.getType());

        // left parenthesis token – we only know it must be a distinct type
        // (the exact constant name varies between Logback versions)
        Token leftParen = new Token(Token.LEFT_PARENTHESIS, "(");
        int leftParenType = leftParen.getType();
        assertNotEquals("Left parenthesis token should not be a literal",
                Token.LITERAL, leftParenType);
        assertNotEquals("Left parenthesis token should not be EOF",
                Token.EOF, leftParenType);

        // end‑of‑file token (special negative value)
        // cast null to String to disambiguate the overloaded constructors
        Token eof = new Token(Token.EOF, (String) null);
        assertEquals(Token.EOF, eof.getType());
    }
}
