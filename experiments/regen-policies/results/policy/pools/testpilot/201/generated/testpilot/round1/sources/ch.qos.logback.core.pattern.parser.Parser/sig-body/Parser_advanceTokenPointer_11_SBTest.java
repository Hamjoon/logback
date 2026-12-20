package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Parser_advanceTokenPointer_11_SBTest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Arrange: create a Parser instance with a simple pattern.
        Parser parser = new Parser("dummy");

        // Use reflection to access the (possibly non‑public) 'pointer' field.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);

        // Capture the initial value of the pointer.
        int initialPointer = (int) pointerField.get(parser);

        // Act: advance the token pointer once.
        parser.advanceTokenPointer();

        // Capture the value after the first advance.
        int afterFirstAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should increase by one after first advance",
                initialPointer + 1, afterFirstAdvance);

        // Act again: advance the token pointer a second time.
        parser.advanceTokenPointer();

        // Capture the value after the second advance.
        int afterSecondAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should increase by one again after second advance",
                afterFirstAdvance + 1, afterSecondAdvance);
    }
}
