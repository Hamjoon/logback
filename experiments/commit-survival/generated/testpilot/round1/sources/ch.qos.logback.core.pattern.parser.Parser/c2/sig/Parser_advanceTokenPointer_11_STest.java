package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 * The test uses reflection to inspect the internal {@code tokenPointer}
 * and {@code tokenList} fields because they are package‑private.
 */
public class Parser_advanceTokenPointer_11_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a parser with a simple pattern that yields several tokens.
        Parser parser = new Parser("%msg%n%date{HH:mm:ss}");

        // Access the private fields that hold the token list and the pointer.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> tokenList = (List<?>) tokenListField.get(parser);

        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);
        int initialPointer = (int) tokenPointerField.get(parser);

        // The parser should start with the pointer at the first token (0).
        // If the implementation uses -1 as the initial value, the test still works
        // because we only check that the pointer increments by one after the call.
        assertTrue("Initial token pointer should be non‑negative or -1", initialPointer >= -1);

        // Advance once and verify that the pointer increased by exactly one.
        parser.advanceTokenPointer();
        int afterFirstAdvance = (int) tokenPointerField.get(parser);
        assertEquals("Token pointer should increase by one after first advance",
                initialPointer + 1, afterFirstAdvance);

        // Advance repeatedly until we run past the last token.
        int size = tokenList.size();
        while ((int) tokenPointerField.get(parser) < size) {
            parser.advanceTokenPointer();
        }

        // After moving past the last token the pointer should be equal to the size of the list.
        int finalPointer = (int) tokenPointerField.get(parser);
        assertEquals("After advancing past the end, token pointer should equal token list size",
                size, finalPointer);
    }
}
