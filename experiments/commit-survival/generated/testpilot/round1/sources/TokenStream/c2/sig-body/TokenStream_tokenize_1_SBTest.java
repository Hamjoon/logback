package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws ScanException {
        // Simple pattern containing a literal, a keyword and another literal
        String pattern = "Hello %msg World";

        // TokenStream requires an escape util; RegularEscapeUtil is the default implementation
        TokenStream tokenStream = new TokenStream(pattern, new RegularEscapeUtil());

        // Perform tokenisation
        List<Token> tokens = tokenStream.tokenize();

        // Verify the number of tokens produced
        assertEquals("Expected three tokens (literal, keyword, literal)", 3, tokens.size());

        // First token – literal "Hello "
        Token t0 = tokens.get(0);
        assertEquals("First token should be a literal", Token.LITERAL, t0.getType());
        assertEquals("Literal value mismatch", "Hello ", t0.getValue());

        // Second token – simple keyword "msg"
        Token t1 = tokens.get(1);
        assertEquals("Second token should be a simple keyword", Token.SIMPLE_KEYWORD, t1.getType());
        assertEquals("Keyword value mismatch", "msg", t1.getValue());

        // Third token – literal " World"
        Token t2 = tokens.get(2);
        assertEquals("Third token should be a literal", Token.LITERAL, t2.getType());
        assertEquals("Literal value mismatch", " World", t2.getValue());
    }
}
