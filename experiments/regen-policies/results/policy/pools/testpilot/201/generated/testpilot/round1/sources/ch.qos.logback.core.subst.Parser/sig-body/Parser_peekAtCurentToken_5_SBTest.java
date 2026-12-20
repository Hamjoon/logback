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
 * Tests for {@link Parser#peekAtCurentToken()}.
 */
public class Parser_peekAtCurentToken_5_SBTest {

    @Test
    public void testPeekAtCurentToken() throws Exception {
        // Create a Parser instance (the constructor argument is irrelevant for this test)
        Parser parser = new Parser("");

        // Build a token list with two distinct tokens
        List<Parser.Token> tokenList = new ArrayList<>();
        Parser.Token tokenA = new Parser.Token(0, "first");
        Parser.Token tokenB = new Parser.Token(1, "second");
        tokenList.add(tokenA);
        tokenList.add(tokenB);

        // Inject the token list and pointer via reflection (fields are package‑private)
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);

        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // ---- Scenario 1: pointer points to the first token ----
        pointerField.setInt(parser, 0);
        Parser.Token result1 = parser.peekAtCurentToken();
        assertSame("When pointer < tokenList.size(), the token at the pointer must be returned",
                tokenA, result1);

        // ---- Scenario 2: pointer points to the second token ----
        pointerField.setInt(parser, 1);
        Parser.Token result2 = parser.peekAtCurentToken();
        assertSame("When pointer < tokenList.size(), the token at the pointer must be returned",
                tokenB, result2);

        // ---- Scenario 3: pointer is past the end of the list ----
        pointerField.setInt(parser, tokenList.size()); // 2 in this case
        Parser.Token result3 = parser.peekAtCurentToken();
        assertNull("When pointer >= tokenList.size(), null must be returned", result3);
    }
}
