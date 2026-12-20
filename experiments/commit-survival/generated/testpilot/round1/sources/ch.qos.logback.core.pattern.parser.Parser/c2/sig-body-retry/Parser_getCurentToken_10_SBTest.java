package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_getCurentToken_10_SBTest {

    @Test
    public void testGetCurentToken() throws Exception {
        // Create a Parser instance (the pattern itself is irrelevant for this test)
        Parser parser = new Parser("%msg");

        // Obtain the (non‑public) Token class via reflection
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token");

        // Create a mock Token instance
        Object mockToken = Mockito.mock(tokenClass);

        // Build a token list containing the mock token (raw List to avoid generic type issues)
        List<Object> tokenList = new ArrayList<>();
        tokenList.add(mockToken);

        // Inject the token list into the parser instance
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // Access the private 'pointer' field
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Obtain the private getCurentToken() method
        Method getCurentTokenMethod = Parser.class.getDeclaredMethod("getCurentToken");
        getCurentTokenMethod.setAccessible(true);

        // Scenario 1: pointer is within bounds – should return the current token
        pointerField.setInt(parser, 0);
        Object tokenReturned = getCurentTokenMethod.invoke(parser);
        assertSame(
                "When pointer < tokenList.size(), getCurentToken should return the token at that position",
                mockToken,
                tokenReturned
        );

        // Scenario 2: pointer is equal to size – should return null
        pointerField.setInt(parser, tokenList.size());
        tokenReturned = getCurentTokenMethod.invoke(parser);
        assertNull(
                "When pointer >= tokenList.size(), getCurentToken should return null",
                tokenReturned
        );
    }
}
