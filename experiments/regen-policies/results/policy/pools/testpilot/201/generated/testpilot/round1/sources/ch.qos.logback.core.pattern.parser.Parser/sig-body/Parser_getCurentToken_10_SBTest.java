package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ContextAwareBase;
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

        // Prepare a mock Token and a token list containing it
        Parser.Token mockToken = Mockito.mock(Parser.Token.class);
        List<Parser.Token> tokenList = new ArrayList<>();
        tokenList.add(mockToken);

        // Inject the token list into the parser via reflection
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // ---- Scenario 1: pointer points to a valid token ----
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0); // pointer < tokenList.size()

        // Verify that getCurentToken returns the token at the current pointer
        assertSame("Expected the current token to be the mock token", mockToken, parser.getCurentToken());

        // ---- Scenario 2: pointer is beyond the last token ----
        pointerField.setInt(parser, tokenList.size()); // pointer == tokenList.size()

        // Verify that getCurentToken returns null when no more tokens are available
        assertNull("Expected null when pointer is beyond the token list", parser.getCurentToken());
    }
}
