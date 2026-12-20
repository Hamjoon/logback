package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 * The test verifies that the internal pointer is incremented by exactly one
 * each time the method is invoked.
 */
public class Parser_advanceTokenPointer_2_SBTest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Arrange: create a Parser instance with a simple pattern.
        // The Parser constructor expects a List<Token>, so we first tokenize the pattern.
        Tokenizer tokenizer = new Tokenizer();
        List<Token> tokenList = tokenizer.tokenize("test");
        Parser parser = new Parser(tokenList);

        // Use reflection to obtain the (presumably) private field that holds the pointer.
        // In the current Logback implementation the field is named "ptr".
        Field pointerField = Parser.class.getDeclaredField("ptr");
        pointerField.setAccessible(true);

        // Capture the initial pointer value.
        int initialPointer = (int) pointerField.get(parser);

        // Act: advance the pointer once.
        parser.advanceTokenPointer();

        // Assert: pointer should have increased by exactly one.
        int afterFirstAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should be incremented by 1 after first advance",
                initialPointer + 1, afterFirstAdvance);

        // Act: advance the pointer a second time.
        parser.advanceTokenPointer();

        // Assert: pointer should have increased by another one (total +2).
        int afterSecondAdvance = (int) pointerField.get(parser);
        assertEquals("Pointer should be incremented by 2 after two advances",
                initialPointer + 2, afterSecondAdvance);
    }
}
