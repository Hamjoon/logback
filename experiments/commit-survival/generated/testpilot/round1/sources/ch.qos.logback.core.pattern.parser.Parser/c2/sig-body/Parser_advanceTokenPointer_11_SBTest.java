package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 */
public class Parser_advanceTokenPointer_11_SBTest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a parser instance with a simple pattern.
        Parser parser = new Parser("%msg");

        // Access the private 'pointer' field via reflection.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Record the initial value of the pointer.
        int before = (int) pointerField.get(parser);

        // Invoke the method under test.
        parser.advanceTokenPointer();

        // Record the value after the call.
        int after = (int) pointerField.get(parser);

        // Verify that the pointer has been incremented by exactly one.
        assertEquals("Pointer should be incremented by one", before + 1, after);
    }
}
