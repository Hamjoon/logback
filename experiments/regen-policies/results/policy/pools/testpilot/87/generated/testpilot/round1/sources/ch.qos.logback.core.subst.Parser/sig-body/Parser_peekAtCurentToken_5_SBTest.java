package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() {
        // Create a parser with a simple literal string – this will generate at least one token.
        Parser parser = new Parser("simpleTestString");

        // The first call to peekAtCurentToken should return the first token (not null).
        Parser.Token firstToken = parser.peekAtCurentToken();
        assertNotNull("peekAtCurentToken should return the first token when pointer is within bounds", firstToken);

        // Consume tokens until the token list is exhausted.
        while (parser.nextToken() != null) {
            // keep consuming
        }

        // After all tokens have been consumed, pointer is past the end of the list,
        // so peekAtCurentToken must return null.
        assertNull("peekAtCurentToken should return null when pointer is beyond the token list", parser.peekAtCurentToken());
    }
}
