package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Parser#peekAtCurentToken()}.
 */
public class Parser_peekAtCurentToken_5_STest {

    @Test
    public void testPeekAtCurentToken() {
        // Create a parser with a simple literal pattern.
        Parser parser = new Parser("abc");

        // The first token should be a LITERAL token.
        Parser.Token firstPeek = parser.peekAtCurentToken();
        assertNotNull("peekAtCurentToken should not return null", firstPeek);
        assertEquals("First token should be LITERAL", Parser.Token.LITERAL, firstPeek);

        // Calling peek again must return the same token (no consumption).
        Parser.Token secondPeek = parser.peekAtCurentToken();
        assertSame("Subsequent peek should return the same token instance", firstPeek, secondPeek);

        // Consuming the token with nextToken must return the same token.
        Parser.Token consumed = parser.nextToken();
        assertSame("nextToken should return the token that was peeked", firstPeek, consumed);

        // After the literal token is consumed, the parser should be at END.
        Parser.Token afterConsumePeek = parser.peekAtCurentToken();
        assertNotNull("peekAtCurentToken after consuming should not be null", afterConsumePeek);
        assertEquals("After consuming the only token, parser should be at END", Parser.Token.END, afterConsumePeek);
    }
}
