package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_toString_4_SBTest {

    @Test
    public void testToString() {
        // Token with a null value – should omit the value part.
        Token percentToken = new Token(Token.Type.PERCENT);
        assertEquals("Token(%)", percentToken.toString());

        // Token with a non‑null value – should include the quoted value.
        Token literalToken = new Token(Token.Type.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", literalToken.toString());

        // Another non‑null case for a different type.
        Token optionToken = new Token(Token.Type.OPTION, "myOption");
        assertEquals("Token(OPTION, \"myOption\")", optionToken.toString());

        // Ensure the FORMAT_MODIFIER type works as expected with null value.
        Token formatModToken = new Token(Token.Type.FORMAT_MODIFIER);
        assertEquals("Token(FormatModifier)", formatModToken.toString());

        // Composite keyword with a value.
        Token compositeToken = new Token(Token.Type.COMPOSITE_KEYWORD, "comp");
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", compositeToken.toString());
    }
}
