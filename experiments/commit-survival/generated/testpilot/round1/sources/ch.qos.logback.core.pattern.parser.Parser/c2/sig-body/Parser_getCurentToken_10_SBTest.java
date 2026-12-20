package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_getCurentToken_10_SBTest {

    @Test
    public void testGetCurentToken() throws Exception {
        // Create a Parser instance (the pattern itself is irrelevant for this test)
        Parser parser = new Parser("%msg");

        // Prepare a mock Token instance
        Parser.Token mockToken = Mockito.mock(Parser.Token.class);

        // Build a token list containing the mock token
        List<Parser.Token> tokenList = new ArrayList<>();
        tokenList.add(mockToken);

        // Use reflection to inject the token list and manipulate the pointer field
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Scenario 1: pointer is within bounds – should return the current token
        pointerField.setInt(parser, 0);
        assertSame("When pointer < tokenList.size(), getCurentToken should return the token at that position",
                mockToken, parser.getCurentToken());

        // Scenario 2: pointer is equal to size – should return null
        pointerField.setInt(parser, tokenList.size());
        assertNull("When pointer >= tokenList.size(), getCurentToken should return null",
                parser.getCurentToken());
    }
}
