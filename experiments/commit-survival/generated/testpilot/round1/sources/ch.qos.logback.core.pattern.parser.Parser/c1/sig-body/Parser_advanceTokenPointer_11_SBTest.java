package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 */
public class Parser_advanceTokenPointer_11_SBTest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a Parser instance with a simple pattern.
        Parser parser = new Parser("dummy");

        // Access the private 'pointer' field via reflection.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Record the initial pointer value.
        int initialPointer = (int) pointerField.get(parser);

        // Invoke the method under test.
        parser.advanceTokenPointer();

        // Verify that the pointer has been incremented by exactly one.
        int afterPointer = (int) pointerField.get(parser);
        assertEquals("Pointer should be incremented by one", initialPointer + 1, afterPointer);
    }
}
