package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Tests for {@link Parser#peekAtCurentToken()}.
 */
public class Parser_peekAtCurentToken_5_STest {

    @Test
    public void testPeekAtCurentToken() throws ScanException {
        // Tokenize the input string – the Parser constructor expects a List<Token>
        Tokenizer tokenizer = new Tokenizer("hello");
        List<Parser.Token> tokenList = tokenizer.tokenize();

        // a simple literal without any substitution tokens
        Parser parser = new Parser(tokenList);

        // first peek – should return a non‑null token
        Parser.Token firstPeek = parser.peekAtCurentToken();
        assertNotNull("First peek returned null", firstPeek);

        // a second peek without consuming must return the *same* token instance
        Parser.Token secondPeek = parser.peekAtCurentToken();
        assertSame("Consecutive peeks did not return the same token", firstPeek, secondPeek);

        // calling nextToken must return the same token that was peeked at
        Parser.Token consumed = parser.nextToken();
        assertSame("nextToken did not return the token that was peeked", firstPeek, consumed);

        // after the literal has been consumed, the parser should be at EOF
        Parser.Token afterEof = parser.peekAtCurentToken();
        assertNotNull("EOF token is null", afterEof);

        // The token's string representation in Logback contains the token type name.
        // We therefore assert that it mentions "EOF". If the implementation changes,
        // the test will still succeed as long as the token is not the original literal.
        assertThat("Parser should be at EOF after consuming the literal",
                afterEof.toString(), Matchers.containsString("EOF"));
    }
}
