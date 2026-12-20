package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_advanceTokenPointer_11_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a parser with a simple pattern that yields a few tokens.
        Parser parser = new Parser("%msg %level %logger");

        // Access the private fields that hold the token pointer and the token list.
        Field pointerField = Parser.class.getDeclaredField("tokenPointer");
        pointerField.setAccessible(true);
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<?> tokenList = (List<?>) tokenListField.get(parser);
        int tokenCount = tokenList.size();

        // Initial pointer value (should be 0 before any advancement).
        int initialPointer = (int) pointerField.get(parser);
        assertEquals("Initial token pointer should be 0", 0, initialPointer);

        // Advance once and verify the pointer increments by one.
        parser.advanceTokenPointer();
        int afterOneAdvance = (int) pointerField.get(parser);
        assertEquals("Token pointer should increment by one after first advance",
                initialPointer + 1, afterOneAdvance);

        // Advance repeatedly until we reach the end of the token list.
        while ((int) pointerField.get(parser) < tokenCount) {
            parser.advanceTokenPointer();
        }

        int pointerAtEnd = (int) pointerField.get(parser);
        assertEquals("Token pointer should equal token list size after exhausting tokens",
                tokenCount, pointerAtEnd);

        // Further calls to advanceTokenPointer must not move the pointer beyond the list size.
        parser.advanceTokenPointer();
        int pointerAfterExtraAdvance = (int) pointerField.get(parser);
        assertEquals("Token pointer must remain unchanged when already at the end",
                tokenCount, pointerAfterExtraAdvance);
    }
}
