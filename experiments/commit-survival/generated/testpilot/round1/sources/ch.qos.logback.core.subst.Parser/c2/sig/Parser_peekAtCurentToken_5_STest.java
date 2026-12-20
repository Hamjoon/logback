package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import static org.junit.Assert.*;

public class Parser_peekAtCurentToken_5_STest {

    @Test
    public void testPeekAtCurentToken() throws ScanException {
        // ----- simple literal input -----
        Parser literalParser = new Parser("abc");
        // peek should report a LITERAL token without consuming it
        assertEquals(Parser.Token.LITERAL, literalParser.peekAtCurentToken());
        // a second peek must return the same token
        assertEquals(Parser.Token.LITERAL, literalParser.peekAtCurentToken());
        // now actually consume the token
        assertEquals(Parser.Token.LITERAL, literalParser.nextToken());
        // after the literal the parser should be at EOF
        assertEquals(Parser.Token.EOF, literalParser.peekAtCurentToken());

        // ----- input that starts with a substitution token -----
        Parser startTokenParser = new Parser("${var}");
        // the first token must be the START_TOKEN (i.e. "${")
        assertEquals(Parser.Token.START_TOKEN, startTokenParser.peekAtCurentToken());
        // consuming it should still leave the parser in a consistent state
        assertEquals(Parser.Token.START_TOKEN, startTokenParser.nextToken());
        // after the start token the next token is the variable name as a LITERAL
        assertEquals(Parser.Token.LITERAL, startTokenParser.peekAtCurentToken());
        // consume the variable name
        assertEquals(Parser.Token.LITERAL, startTokenParser.nextToken());
        // finally the END_TOKEN ("}") should be observed
        assertEquals(Parser.Token.END_TOKEN, startTokenParser.peekAtCurentToken());
        assertEquals(Parser.Token.END_TOKEN, startTokenParser.nextToken());
        // and then EOF
        assertEquals(Parser.Token.EOF, startTokenParser.peekAtCurentToken());
    }
}
