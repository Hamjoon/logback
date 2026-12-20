package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 */
public class Parser_advanceTokenPointer_2_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Arrange: create a parser with a simple pattern.
        // The Parser class provides a static factory method that accepts a pattern string.
        Parser parser = Parser.parse("test");

        // Use reflection to obtain the private fields we want to inspect.
        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);
        Field tokenField = Parser.class.getDeclaredField("token");
        tokenField.setAccessible(true);

        // Capture the initial state.
        int initialPointer = tokenPointerField.getInt(parser);
        int initialToken = tokenField.getInt(parser);

        // Act: advance the token pointer.
        parser.advanceTokenPointer();

        // Assert: the token pointer should have been incremented by one.
        int afterPointer = tokenPointerField.getInt(parser);
        assertEquals("Token pointer should be incremented by 1", initialPointer + 1, afterPointer);

        // Assert: the current token should be reset (the implementation resets it to -1).
        int afterToken = tokenField.getInt(parser);
        assertEquals("Token should be reset to -1 after advancing", -1, afterToken);
    }
}
