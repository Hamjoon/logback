package ch.qos.logback.core.subst;

import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_advanceTokenPointer_2_SBTest {

    @Test
    public void testAdvanceTokenPointer() {
        // Arrange: create a fresh Parser instance with an empty token list.
        List<Token> tokens = Collections.emptyList();
        Parser parser = new Parser(tokens);

        // The initial pointer value in the real Parser implementation is -1.
        // Verify the initial state before any advancement.
        assertEquals("Initial pointer should be -1", -1, parser.pointer);

        // Act: advance the pointer once.
        parser.advanceTokenPointer();

        // Assert: pointer should now be 0.
        assertEquals("Pointer should be incremented to 0 after first advance", 0, parser.pointer);

        // Act: advance the pointer a second time.
        parser.advanceTokenPointer();

        // Assert: pointer should now be 1.
        assertEquals("Pointer should be incremented to 1 after second advance", 1, parser.pointer);
    }
}
