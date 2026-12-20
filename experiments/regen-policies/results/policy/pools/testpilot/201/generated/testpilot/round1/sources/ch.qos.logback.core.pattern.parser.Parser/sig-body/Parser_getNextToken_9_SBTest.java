package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_getNextToken_9_SBTest {

    @Test
    public void testGetNextToken() throws Exception {
        // Create a Parser instance – the concrete class is not abstract in the current Logback version.
        Parser parser = new Parser("");

        // Prepare a list of dummy tokens.
        List<Parser.Token> dummyTokens = new ArrayList<>();

        // Token constructor: Token(int type, String value)
        // Use the public constants defined in Parser.Token for the type.
        Parser.Token token1 = new Parser.Token(Parser.Token.LITERAL, "first");
        Parser.Token token2 = new Parser.Token(Parser.Token.LITERAL, "second");
        dummyTokens.add(token1);
        dummyTokens.add(token2);

        // Inject the token list into the parser via reflection.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, dummyTokens);

        // Also reset the pointer to 0 (the default, but we set it explicitly for clarity).
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);

        // First call – should return the first token.
        Parser.Token result1 = parser.getNextToken();
        assertNotNull("First token should not be null", result1);
        assertSame("First token should be the one we inserted", token1, result1);

        // Second call – should return the second token.
        Parser.Token result2 = parser.getNextToken();
        assertNotNull("Second token should not be null", result2);
        assertSame("Second token should be the one we inserted", token2, result2);

        // Third call – no more tokens, should return null.
        Parser.Token result3 = parser.getNextToken();
        assertNull("When token list is exhausted, getNextToken should return null", result3);
    }
}
