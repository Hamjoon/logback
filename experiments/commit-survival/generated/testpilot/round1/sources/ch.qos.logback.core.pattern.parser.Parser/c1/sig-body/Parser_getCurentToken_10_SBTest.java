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
        // Create a Parser instance (empty pattern is sufficient for this test)
        Parser parser = new Parser("");

        // Prepare a mock Token and a token list containing it
        Parser.Token mockToken = Mockito.mock(Parser.Token.class);
        List<Parser.Token> tokenList = new ArrayList<>();
        tokenList.add(mockToken);

        // Inject the token list into the parser via reflection
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // Set the pointer to the first element (valid index)
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);

        // Verify that getCurentToken returns the token at the current pointer
        assertSame("When pointer is within bounds, the current token should be returned",
                mockToken, parser.getCurentToken());

        // Move the pointer past the end of the list
        pointerField.setInt(parser, tokenList.size());

        // Verify that getCurentToken returns null when the pointer is out of range
        assertNull("When pointer is beyond the token list, null should be returned",
                parser.getCurentToken());
    }
}
