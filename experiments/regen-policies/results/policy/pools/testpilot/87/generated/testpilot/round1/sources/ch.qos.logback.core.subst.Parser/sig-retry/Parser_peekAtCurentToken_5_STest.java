package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_peekAtCurentToken_5_STest {

    @Test
    public void testPeekAtCurentToken() throws ScanException {
        // Arrange: build a token list that represents a simple literal followed by EOF.
        List<Parser.Token> tokens = new ArrayList<>();
        tokens.add(Parser.Token.LITERAL);
        tokens.add(Parser.Token.EOF);
        Parser parser = new Parser(tokens);

        // Act: peek at the current token without consuming it.
        Parser.Token firstPeek = parser.peekAtCurrentToken();

        // Assert: the first peek must be a LITERAL token.
        assertEquals(Parser.Token.LITERAL, firstPeek);

        // Act again: a second peek must return the same token instance (no state change).
        Parser.Token secondPeek = parser.peekAtCurrentToken();

        // Assert: both peeks are identical.
        assertSame(firstPeek, secondPeek);

        // Consume the token with nextToken() – it should be the same LITERAL token.
        Parser.Token consumed = parser.nextToken();
        assertEquals(firstPeek, consumed);

        // After the literal is consumed, the next token should be EOF.
        Parser.Token eof = parser.nextToken();
        assertEquals(Parser.Token.EOF, eof);
    }
}
