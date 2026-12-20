package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code peekAtCurentToken()} method of {@link Parser}.
 * The method should return the token at the current pointer when the pointer
 * is within the token list and {@code null} when the pointer is past the end.
 */
public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() throws Exception {
        // Create a Parser instance – an empty pattern is sufficient.
        Parser parser = new Parser("");

        // --------------------------------------------------------------------
        // Prepare a token list containing a single mocked Token.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Parser.Token> tokenList = new ArrayList<>();
        Parser.Token mockToken = Mockito.mock(Parser.Token.class);
        tokenList.add(mockToken);

        // Use reflection to inject the token list into the parser.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        // --------------------------------------------------------------------
        // Scenario 1: pointer points to a valid token (index 0).
        // --------------------------------------------------------------------
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, 0);

        Parser.Token result = parser.peekAtCurentToken();
        assertSame("When pointer is within bounds, the token at that position must be returned",
                mockToken, result);

        // --------------------------------------------------------------------
        // Scenario 2: pointer is past the end of the list (index == size).
        // --------------------------------------------------------------------
        pointerField.setInt(parser, tokenList.size()); // i.e., 1

        result = parser.peekAtCurentToken();
        assertNull("When pointer is beyond the token list, null must be returned", result);
    }
}
