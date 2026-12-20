package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

/**
 * Fixed test for {@link Parser#advanceTokenPointer()}.
 *
 * The original test tried to instantiate {@code Parser} with a {@code String}
 * argument, but the available public constructor expects a {@code List<Token>}.
 * This version creates a minimal token list containing a single literal token
 * and uses it to construct the parser. The rest of the test remains unchanged.
 */
public class Parser_advanceTokenPointer_2_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a single literal token that represents the string "sample".
        Token literalToken = new Token(Token.Type.LITERAL, "sample");
        List<Token> tokenList = Collections.singletonList(literalToken);

        // Initialise a Parser with the token list.
        Parser parser = new Parser(tokenList);

        // Access the private 'tokenPointer' field via reflection.
        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);

        // Capture the value before advancing.
        int before = (int) tokenPointerField.get(parser);

        // Invoke the method under test.
        parser.advanceTokenPointer();

        // Capture the value after advancing.
        int after = (int) tokenPointerField.get(parser);

        // Verify that the pointer has moved forward by exactly one position.
        assertEquals("Token pointer should increment by one after advanceTokenPointer()", before + 1, after);
    }
}
