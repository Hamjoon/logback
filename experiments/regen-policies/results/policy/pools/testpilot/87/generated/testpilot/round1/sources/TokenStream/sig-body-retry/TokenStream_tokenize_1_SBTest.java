package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TokenStream_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws Exception {
        // ----- Normal pattern: literal followed by a simple keyword -----
        TokenStream ts1 = new TokenStream("abc%msg");
        List<Token> tokens1 = ts1.tokenize();

        // The TokenStream implementation adds a trailing empty literal token.
        // Therefore we expect three tokens: "abc" (literal), "msg" (keyword) and "" (empty literal).
        assertEquals("Expected exactly three tokens (including trailing empty literal)", 3, tokens1.size());

        Token literalToken = tokens1.get(0);
        assertEquals("First token should be a literal", Token.LITERAL, literalToken.getType());
        assertEquals("Literal value mismatch", "abc", literalToken.getValue());

        Token keywordToken = tokens1.get(1);
        assertEquals("Second token should be a simple keyword", Token.SIMPLE_KEYWORD, keywordToken.getType());
        assertEquals("Keyword value mismatch", "msg", keywordToken.getValue());

        Token trailingLiteral = tokens1.get(2);
        assertEquals("Third token should be a trailing empty literal", Token.LITERAL, trailingLiteral.getType());
        assertEquals("Trailing literal should be empty", "", trailingLiteral.getValue());

        // ----- Malformed pattern: stray '%' at end should trigger ScanException -----
        TokenStream ts2 = new TokenStream("%");
        try {
            ts2.tokenize();
            fail("Expected ScanException due to unexpected end of pattern string");
        } catch (ScanException e) {
            // Verify that the exception message indicates an unexpected end
            assertThat(e.getMessage(), Matchers.containsString("Unexpected end"));
        }
    }
}
