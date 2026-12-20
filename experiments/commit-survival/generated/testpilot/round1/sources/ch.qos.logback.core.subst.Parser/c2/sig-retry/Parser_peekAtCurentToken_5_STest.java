package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_peekAtCurentToken_5_STest {

    @Test
    public void testPeekAtCurentToken() throws ScanException {
        // ----- simple literal input -----
        List<Token> literalTokens = Parser.tokenize("abc");
        Parser literalParser = new Parser(literalTokens);
        // peek should report a LITERAL token without consuming it
        assertEquals(Token.LITERAL, literalParser.peekAtCurrentToken());
        // a second peek must return the same token
        assertEquals(Token.LITERAL, literalParser.peekAtCurrentToken());
        // now actually consume the token
        assertEquals(Token.LITERAL, literalParser.nextToken());
        // after the literal the parser should be at EOF
        assertEquals(Token.EOF, literalParser.peekAtCurrentToken());

        // ----- input that starts with a substitution token -----
        List<Token> startTokenTokens = Parser.tokenize("${var}");
        Parser startTokenParser = new Parser(startTokenTokens);
        // the first token must be the START_TOKEN (i.e. "${")
        assertEquals(Token.START_TOKEN, startTokenParser.peekAtCurrentToken());
        // consuming it should still leave the parser in a consistent state
        assertEquals(Token.START_TOKEN, startTokenParser.nextToken());
        // after the start token the next token is the variable name as a LITERAL
        assertEquals(Token.LITERAL, startTokenParser.peekAtCurrentToken());
        // consume the variable name
        assertEquals(Token.LITERAL, startTokenParser.nextToken());
        // finally the END_TOKEN ("}") should be observed
        assertEquals(Token.END_TOKEN, startTokenParser.peekAtCurrentToken());
        assertEquals(Token.END_TOKEN, startTokenParser.nextToken());
        // and then EOF
        assertEquals(Token.EOF, startTokenParser.peekAtCurrentToken());
    }
}
