package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.Parser;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mockito;

/**
 * Tests the {@link Parser#getNextToken()} method.
 */
public class Parser_getNextToken_9_SBTest {

    /**
     * A minimal concrete subclass of {@link Parser} that exposes the
     * protected {@code tokenList} and {@code pointer} fields for test setup.
     */
    private static class TestParser extends Parser<Converter> {
        // The Parser class in Logback has a protected constructor that takes a pattern string.
        // We pass an empty pattern because the parsing logic is not exercised here.
        public TestParser() {
            super("");
        }

        /** Allows the test to inject a custom token list. */
        @SuppressWarnings("unchecked")
        public void setTokenList(List<?> tokens) {
            // tokenList is declared as a raw List in the original Parser implementation.
            this.tokenList = (List) tokens;
        }

        /** Allows the test to set the internal pointer to a specific value. */
        public void setPointer(int p) {
            this.pointer = p;
        }
    }

    @Test
    public void testGetNextToken() {
        // Create a parser instance.
        TestParser parser = new TestParser();

        // Prepare mock Token objects.
        Parser.Token token1 = Mockito.mock(Parser.Token.class);
        Parser.Token token2 = Mockito.mock(Parser.Token.class);

        // Assemble a token list containing the two tokens.
        List<Parser.Token> tokenList = new ArrayList<>();
        tokenList.add(token1);
        tokenList.add(token2);

        // Inject the token list and reset the pointer.
        parser.setTokenList(tokenList);
        parser.setPointer(0);

        // First call should return the first token.
        Parser.Token result1 = parser.getNextToken();
        assertSame("First call should return the first token", token1, result1);

        // Second call should return the second token.
        Parser.Token result2 = parser.getNextToken();
        assertSame("Second call should return the second token", token2, result2);

        // Third call should return null because the list is exhausted.
        Parser.Token result3 = parser.getNextToken();
        assertNull("Third call should return null when no more tokens are available", result3);
    }
}
