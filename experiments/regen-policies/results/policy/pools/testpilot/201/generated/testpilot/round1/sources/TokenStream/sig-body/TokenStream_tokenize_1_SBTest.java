package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStream_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws ScanException {
        // -----------------------------------------------------------------
        // 1) Normal pattern – a literal followed by a simple keyword (%msg)
        // -----------------------------------------------------------------
        TokenStream ts = new TokenStream("Hello %msg", new RegularEscapeUtil());
        List<Token> tokens = ts.tokenize();

        // Expect exactly two tokens
        assertEquals("Expected two tokens", 2, tokens.size());

        // First token: literal "Hello "
        Token literalToken = tokens.get(0);
        assertEquals("First token must be a literal", Token.LITERAL, literalToken.getType());
        assertEquals("Literal value mismatch", "Hello ", literalToken.getValue());

        // Second token: simple keyword "msg"
        Token keywordToken = tokens.get(1);
        assertEquals("Second token must be a simple keyword", Token.SIMPLE_KEYWORD, keywordToken.getType());
        assertEquals("Keyword value mismatch", "msg", keywordToken.getValue());

        // ---------------------------------------------------------------
        // 2) Pattern that ends abruptly – should raise ScanException
        // ---------------------------------------------------------------
        TokenStream badTs = new TokenStream("%", new RegularEscapeUtil());
        try {
            badTs.tokenize();
            fail("Expected ScanException due to unexpected end of pattern");
        } catch (ScanException e) {
            // Expected path – verify the message contains a hint about the problem
            assertTrue("Exception message should mention unexpected end",
                    e.getMessage().toLowerCase().contains("unexpected end"));
        }
    }
}
