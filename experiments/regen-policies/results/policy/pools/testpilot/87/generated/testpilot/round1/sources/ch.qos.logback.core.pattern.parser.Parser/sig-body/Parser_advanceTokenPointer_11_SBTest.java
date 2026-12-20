package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Parser_advanceTokenPointer_11_SBTest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Arrange: create a parser instance with a simple pattern.
        Parser parser = new Parser("%msg");

        // Use reflection to obtain the private 'pointer' field.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Capture the initial pointer value.
        int initialPointer = (int) pointerField.get(parser);

        // Act: advance the token pointer once.
        parser.advanceTokenPointer();

        // Assert: pointer should have increased by exactly one.
        int afterFirstAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should increment by 1 after first advance",
                initialPointer + 1, afterFirstAdvance);

        // Act: advance the token pointer a second time.
        parser.advanceTokenPointer();

        // Assert: pointer should have increased by another one.
        int afterSecondAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should increment by 1 after second advance",
                afterFirstAdvance + 1, afterSecondAdvance);
    }
}
