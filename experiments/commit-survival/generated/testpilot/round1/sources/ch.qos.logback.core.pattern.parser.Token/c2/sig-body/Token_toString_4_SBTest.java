package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_4_SBTest {

    @Test
    public void testToString() {
        // Tokens without a value (value == null)
        assertEquals("Token(%)", new Token(Token.PERCENT).toString());
        assertEquals("Token(FormatModifier)", new Token(Token.FORMAT_MODIFIER).toString());
        assertEquals("Token(LITERAL)", new Token(Token.LITERAL).toString());
        assertEquals("Token(OPTION)", new Token(Token.OPTION).toString());
        assertEquals("Token(SIMPLE_KEYWORD)", new Token(Token.SIMPLE_KEYWORD).toString());
        assertEquals("Token(COMPOSITE_KEYWORD)", new Token(Token.COMPOSITE_KEYWORD).toString());
        assertEquals("Token(RIGHT_PARENTHESIS)", new Token(Token.RIGHT_PARENTHESIS).toString());

        // Tokens with a non‑null value
        assertEquals("Token(%, \"%%\")", new Token(Token.PERCENT, "%%").toString());
        assertEquals("Token(FormatModifier, \"-5\")", new Token(Token.FORMAT_MODIFIER, "-5").toString());
        assertEquals("Token(LITERAL, \"hello\")", new Token(Token.LITERAL, "hello").toString());
        assertEquals("Token(OPTION, \"opt\")", new Token(Token.OPTION, "opt").toString());
        assertEquals("Token(SIMPLE_KEYWORD, \"kw\")", new Token(Token.SIMPLE_KEYWORD, "kw").toString());
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", new Token(Token.COMPOSITE_KEYWORD, "comp").toString());
        assertEquals("Token(RIGHT_PARENTHESIS, \")\")", new Token(Token.RIGHT_PARENTHESIS, ")").toString());
    }
}
