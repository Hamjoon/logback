package ch.qos.logback.core.subst;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Parser#peekAtCurrentToken()}.
 *
 * The original test used a constructor that accepted a {@code String} and a miss‑spelled
 * method name {@code peekAtCurentToken()}.  In the current Logback version the
 * {@link Parser} constructor expects a {@code List<Parser.Token>} and the method is
 * correctly named {@code peekAtCurrentToken()}.  This test has been updated to match
 * the actual API while keeping the original intent.
 */
public class Parser_peekAtCurentToken_5_STest {

    @Test
    public void testPeekAtCurrentToken() {
        // Build a token list that represents a single literal token.
        // The parser will automatically treat the end of the list as END.
        List<Parser.Token> tokenList = Collections.singletonList(Parser.Token.LITERAL);
        Parser parser = new Parser(tokenList);

        // The first token should be a LITERAL token.
        Parser.Token firstPeek = parser.peekAtCurrentToken();
        assertNotNull("peekAtCurrentToken should not return null", firstPeek);
        assertEquals("First token should be LITERAL", Parser.Token.LITERAL, firstPeek);

        // Calling peek again must return the same token (no consumption).
        Parser.Token secondPeek = parser.peekAtCurrentToken();
        assertSame("Subsequent peek should return the same token instance", firstPeek, secondPeek);

        // Consuming the token with nextToken must return the same token.
        Parser.Token consumed = parser.nextToken();
        assertSame("nextToken should return the token that was peeked", firstPeek, consumed);

        // After the literal token is consumed, the parser should be at END.
        Parser.Token afterConsumePeek = parser.peekAtCurrentToken();
        assertNotNull("peekAtCurrentToken after consuming should not be null", afterConsumePeek);
        assertEquals("After consuming the only token, parser should be at END",
                Parser.Token.END, afterConsumePeek);
    }
}
