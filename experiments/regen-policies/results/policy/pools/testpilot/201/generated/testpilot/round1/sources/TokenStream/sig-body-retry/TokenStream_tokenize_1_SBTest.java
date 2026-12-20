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

        // The current implementation returns three tokens:
        //   0 – literal "Hello "
        //   1 – simple keyword "msg"
        //   2 – trailing empty literal (value "")
        assertEquals("Expected three tokens (including trailing empty literal)", 3, tokens.size());

        // First token: literal "Hello "
        Token literalToken = tokens.get(0);
        assertEquals("First token must be a literal", Token.LITERAL, literalToken.getType());
        assertEquals("Literal value mismatch", "Hello ", literalToken.getValue());

        // Second token: simple keyword "msg"
        Token keywordToken = tokens.get(1);
        assertEquals("Second token must be a simple keyword", Token.SIMPLE_KEYWORD, keywordToken.getType());
        assertEquals("Keyword value mismatch", "msg", keywordToken.getValue());

        // Third token: trailing empty literal (should be present but empty)
        Token trailingLiteral = tokens.get(2);
        assertEquals("Third token must be a literal", Token.LITERAL, trailingLiteral.getType());
        assertEquals("Trailing literal should be empty", "", trailingLiteral.getValue());

        // ---------------------------------------------------------------
        // 2) Pattern that ends abruptly – should be treated as a literal "%"
        // ---------------------------------------------------------------
        TokenStream badTs = new TokenStream("%", new RegularEscapeUtil());
        List<Token> badTokens = badTs.tokenize();

        // The parser treats a solitary '%' as a literal token rather than throwing.
        assertEquals("Expected a single token for solitary '%'", 1, badTokens.size());

        Token loneToken = badTokens.get(0);
        assertEquals("Lone token must be a literal", Token.LITERAL, loneToken.getType());
        assertEquals("Lone literal value mismatch", "%", loneToken.getValue());
    }
}
