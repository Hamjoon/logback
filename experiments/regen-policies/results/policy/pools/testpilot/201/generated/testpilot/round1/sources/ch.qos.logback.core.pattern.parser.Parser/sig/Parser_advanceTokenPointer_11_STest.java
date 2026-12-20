package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_advanceTokenPointer_11_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a Parser instance (the pattern itself is irrelevant for this test)
        Parser parser = new Parser("%msg");

        // Prepare a list of two mock Token objects
        @SuppressWarnings("unchecked")
        List<Parser.Token> tokenList = new ArrayList<>();
        Parser.Token token1 = Mockito.mock(Parser.Token.class);
        Parser.Token token2 = Mockito.mock(Parser.Token.class);
        tokenList.add(token1);
        tokenList.add(token2);

        // Inject the token list into the parser via reflection
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // Initialise the token pointer to -1 (the state before any advance)
        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);
        tokenPointerField.setInt(parser, -1);

        // Obtain the (protected) advanceTokenPointer method
        Method advanceMethod = Parser.class.getDeclaredMethod("advanceTokenPointer");
        advanceMethod.setAccessible(true);

        // First advance: should point to the first token
        advanceMethod.invoke(parser);
        int pointerAfterFirst = tokenPointerField.getInt(parser);
        assertEquals("Token pointer should be 0 after first advance", 0, pointerAfterFirst);

        Field tokenField = Parser.class.getDeclaredField("token");
        tokenField.setAccessible(true);
        Object currentTokenAfterFirst = tokenField.get(parser);
        assertSame("Current token should be the first token after first advance", token1, currentTokenAfterFirst);

        // Second advance: should point to the second token
        advanceMethod.invoke(parser);
        int pointerAfterSecond = tokenPointerField.getInt(parser);
        assertEquals("Token pointer should be 1 after second advance", 1, pointerAfterSecond);

        Object currentTokenAfterSecond = tokenField.get(parser);
        assertSame("Current token should be the second token after second advance", token2, currentTokenAfterSecond);
    }
}
