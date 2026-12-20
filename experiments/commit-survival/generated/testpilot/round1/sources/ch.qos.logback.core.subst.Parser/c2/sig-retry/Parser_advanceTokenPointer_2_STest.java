package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 *
 * The test verifies that the internal token pointer is incremented
 * correctly and never exceeds the number of tokens produced by the parser.
 */
public class Parser_advanceTokenPointer_2_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Parse the pattern into a list of tokens first.
        List<?> tokenList = Parser.parse("prefix-${var1}-${var2}-suffix");

        // Create a parser instance using the token list.
        Parser parser = new Parser(tokenList);

        // Access the private fields that hold the token list and the pointer.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> internalTokenList = (List<?>) tokenListField.get(parser);

        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);

        // Initial state: pointer should be at the first token (index 0).
        int initialPointer = (int) tokenPointerField.get(parser);
        assertEquals("Initial token pointer should be 0", 0, initialPointer);
        assertFalse("Token list must contain at least one token", internalTokenList.isEmpty());

        // Advance once and verify the pointer moved forward by exactly one.
        parser.advanceTokenPointer();
        int afterOneAdvance = (int) tokenPointerField.get(parser);
        assertEquals("Token pointer should have advanced by one", initialPointer + 1, afterOneAdvance);

        // Repeatedly advance until we reach the end of the token list.
        while ((int) tokenPointerField.get(parser) < internalTokenList.size()) {
            parser.advanceTokenPointer();
        }

        // After exhausting the tokens the pointer must be equal to the list size
        // (i.e., it must not go beyond the last valid index).
        int finalPointer = (int) tokenPointerField.get(parser);
        assertEquals("Token pointer should not exceed token list size after full consumption",
                internalTokenList.size(), finalPointer);
    }
}
