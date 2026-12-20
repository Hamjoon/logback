package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() throws Exception {
        // Create a Parser instance (the constructor does not matter for this test)
        Parser parser = new Parser("");

        // Prepare a list of mock Token objects
        List<Parser.Token> tokenList = new ArrayList<>();
        Parser.Token firstToken = Mockito.mock(Parser.Token.class);
        Parser.Token secondToken = Mockito.mock(Parser.Token.class);
        tokenList.add(firstToken);
        tokenList.add(secondToken);

        // Inject the token list into the parser via reflection
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // Inject the pointer field via reflection
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Case 1: pointer points inside the list – should return the current token
        pointerField.setInt(parser, 0);
        assertSame("When pointer < tokenList.size(), peekAtCurentToken should return the token at pointer",
                firstToken, parser.peekAtCurentToken());

        // Case 2: pointer is exactly at the end of the list – should return null
        pointerField.setInt(parser, tokenList.size());
        assertNull("When pointer >= tokenList.size(), peekAtCurentToken should return null",
                parser.peekAtCurentToken());
    }
}
