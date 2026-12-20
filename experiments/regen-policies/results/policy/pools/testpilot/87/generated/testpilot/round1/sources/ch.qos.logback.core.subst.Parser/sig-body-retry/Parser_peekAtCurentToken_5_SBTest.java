package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() {
        // Use the public factory method to obtain a parser for a simple literal string.
        // This will generate at least one token internally.
        Parser parser = Parser.parse("simpleTestString");

        // The first call to peekAtCurrentToken should return the first token (not null).
        Parser.Token firstToken = parser.peekAtCurrentToken();
        assertNotNull(
                "peekAtCurrentToken should return the first token when pointer is within bounds",
                firstToken);

        // Consume tokens until the token list is exhausted.
        while (parser.nextToken() != null) {
            // keep consuming
        }

        // After all tokens have been consumed, the pointer is past the end of the list,
        // so peekAtCurrentToken must return null.
        assertNull(
                "peekAtCurrentToken should return null when pointer is beyond the token list",
                parser.peekAtCurrentToken());
    }
}
