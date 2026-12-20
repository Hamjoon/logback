package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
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
        // Create a parser with a pattern that yields several tokens.
        Parser parser = new Parser("prefix-${var1}-${var2}-suffix");

        // Access the private fields that hold the token list and the pointer.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> tokenList = (List<?>) tokenListField.get(parser);

        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);

        // Initial state: pointer should be at the first token (index 0).
        int initialPointer = (int) tokenPointerField.get(parser);
        assertEquals("Initial token pointer should be 0", 0, initialPointer);
        assertFalse("Token list must contain at least one token", tokenList.isEmpty());

        // Advance once and verify the pointer moved forward by exactly one.
        parser.advanceTokenPointer();
        int afterOneAdvance = (int) tokenPointerField.get(parser);
        assertEquals("Token pointer should have advanced by one", initialPointer + 1, afterOneAdvance);

        // Repeatedly advance until we reach the end of the token list.
        while ((int) tokenPointerField.get(parser) < tokenList.size()) {
            parser.advanceTokenPointer();
        }

        // After exhausting the tokens the pointer must be equal to the list size
        // (i.e., it must not go beyond the last valid index).
        int finalPointer = (int) tokenPointerField.get(parser);
        assertEquals("Token pointer should not exceed token list size after full consumption",
                tokenList.size(), finalPointer);
    }
}
