package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_4_SBTest {

    @Test
    public void testToString() {
        // Token with no value
        Token percentToken = new Token(Token.Type.PERCENT);
        assertEquals("Token(%)", percentToken.toString());

        // Token with a value
        Token formatModifierToken = new Token(Token.Type.FORMAT_MODIFIER, "5");
        assertEquals("Token(FormatModifier, \"5\")", formatModifierToken.toString());

        // LITERAL without value
        Token literalToken = new Token(Token.Type.LITERAL);
        assertEquals("Token(LITERAL)", literalToken.toString());

        // OPTION with a value
        Token optionToken = new Token(Token.Type.OPTION, "opt");
        assertEquals("Token(OPTION, \"opt\")", optionToken.toString());

        // COMPOSITE_KEYWORD without value
        Token compositeKeywordToken = new Token(Token.Type.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", compositeKeywordToken.toString());

        // RIGHT_PARENTHESIS without value
        Token rightParenToken = new Token(Token.Type.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", rightParenToken.toString());

        // SIMPLE_KEYWORD with a value
        Token simpleKeywordToken = new Token(Token.Type.SIMPLE_KEYWORD, "msg");
        assertEquals("Token(SIMPLE_KEYWORD, \"msg\")", simpleKeywordToken.toString());
    }
}
