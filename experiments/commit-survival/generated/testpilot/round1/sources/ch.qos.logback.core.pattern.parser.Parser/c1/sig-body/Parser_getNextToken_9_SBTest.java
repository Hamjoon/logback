package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@link Parser#getNextToken()} method.
 *
 * The test creates a {@link Parser} instance, injects a fabricated token list
 * via reflection and then verifies that {@code getNextToken()} returns the
 * tokens in order and finally returns {@code null} when the list is exhausted.
 */
public class Parser_getNextToken_9_SBTest {

    @Test
    public void testGetNextToken() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a Parser instance (the pattern itself is irrelevant for this
        //    test because we will replace the internal token list via reflection).
        // --------------------------------------------------------------------
        Parser parser = new Parser("");   // empty pattern – we will not use the real parser logic

        // --------------------------------------------------------------------
        // 2. Prepare a list of three mock Token objects.
        // --------------------------------------------------------------------
        Token token1 = Mockito.mock(Token.class);
        Token token2 = Mockito.mock(Token.class);
        Token token3 = Mockito.mock(Token.class);
        List<Token> mockTokenList = new ArrayList<>();
        mockTokenList.add(token1);
        mockTokenList.add(token2);
        mockTokenList.add(token3);

        // --------------------------------------------------------------------
        // 3. Inject the mock token list and reset the pointer to 0 using reflection.
        // --------------------------------------------------------------------
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, mockTokenList);

        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);

        // --------------------------------------------------------------------
        // 4. Verify that getNextToken() returns the tokens in the correct order.
        // --------------------------------------------------------------------
        assertSame("First call should return the first token", token1, parser.getNextToken());
        assertSame("Second call should return the second token", token2, parser.getNextToken());
        assertSame("Third call should return the third token", token3, parser.getNextToken());

        // --------------------------------------------------------------------
        // 5. After all tokens have been consumed, the method must return null.
        // --------------------------------------------------------------------
        assertNull("When the token list is exhausted, getNextToken() must return null", parser.getNextToken());

        // --------------------------------------------------------------------
        // 6. Ensure that the internal pointer has been advanced to the size of the list.
        // --------------------------------------------------------------------
        int pointerAfterExhaustion = pointerField.getInt(parser);
        assertEquals("Pointer should be equal to token list size after exhaustion",
                mockTokenList.size(), pointerAfterExhaustion);
    }
}
