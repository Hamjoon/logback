package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 */
public class Parser_advanceTokenPointer_2_SBTest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Arrange: create a parser with a simple token list.
        List<Token> tokens = Collections.singletonList(new Token(Token.Type.LITERAL, "simple"));
        Parser parser = new Parser(tokens);

        // Use reflection to read the private 'pointer' field.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // The initial pointer value should be 0 (the parser starts before the first token).
        int initialPointer = (int) pointerField.get(parser);
        assertEquals("Initial pointer should be 0", 0, initialPointer);

        // Act: advance the token pointer once.
        parser.advanceTokenPointer();

        // Assert: the pointer should have been incremented by exactly one.
        int afterFirstAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should be incremented by 1 after first advance",
                initialPointer + 1, afterFirstAdvance);

        // Act again: advance a second time.
        parser.advanceTokenPointer();

        // Assert: pointer should now be two steps ahead of the original value.
        int afterSecondAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should be incremented by 2 after two advances",
                initialPointer + 2, afterSecondAdvance);
    }
}
