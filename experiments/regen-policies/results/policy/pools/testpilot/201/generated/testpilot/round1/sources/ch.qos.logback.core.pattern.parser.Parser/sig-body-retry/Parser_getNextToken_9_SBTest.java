package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_getNextToken_9_SBTest {

    @Test
    public void testGetNextToken() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a Parser instance – the concrete class is not abstract in
        //    the current Logback version.
        // -----------------------------------------------------------------
        Parser parser = new Parser("");

        // -----------------------------------------------------------------
        // 2. Obtain the private inner class Parser$Token via reflection.
        // -----------------------------------------------------------------
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token");

        // The constructor signature is (int type, String value)
        Constructor<?> tokenCtor = tokenClass.getDeclaredConstructor(int.class, String.class);
        tokenCtor.setAccessible(true);

        // -----------------------------------------------------------------
        // 3. Retrieve the token type constants (e.g., LITERAL) from the inner class.
        // -----------------------------------------------------------------
        Field literalField = tokenClass.getDeclaredField("LITERAL");
        literalField.setAccessible(true);
        int LITERAL = literalField.getInt(null); // static field, instance = null

        // -----------------------------------------------------------------
        // 4. Create two dummy token instances.
        // -----------------------------------------------------------------
        Object token1 = tokenCtor.newInstance(LITERAL, "first");
        Object token2 = tokenCtor.newInstance(LITERAL, "second");

        // -----------------------------------------------------------------
        // 5. Build a raw List (type erasure) and inject it into the parser.
        // -----------------------------------------------------------------
        List<Object> dummyTokens = new ArrayList<>();
        dummyTokens.add(token1);
        dummyTokens.add(token2);

        // tokenList field is declared as List<Token>
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, dummyTokens);

        // Reset the pointer to the start of the list.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);

        // -----------------------------------------------------------------
        // 6. Invoke getNextToken() and verify the returned objects.
        // -----------------------------------------------------------------
        Object result1 = parser.getNextToken(); // return type is the hidden Token class
        assertNotNull("First token should not be null", result1);
        assertSame("First token should be the one we inserted", token1, result1);

        Object result2 = parser.getNextToken();
        assertNotNull("Second token should not be null", result2);
        assertSame("Second token should be the one we inserted", token2, result2);

        Object result3 = parser.getNextToken();
        assertNull("When token list is exhausted, getNextToken should return null", result3);
    }
}
