package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_advanceTokenPointer_2_SBTest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Arrange: create a Parser instance with a minimal token list.
        // The Parser constructor expects a List<Token>, not a raw pattern string.
        List<Token> dummyTokens = Collections.singletonList(
                new Token(Token.Type.LITERAL, "dummy-pattern")
        );
        Parser parser = new Parser(dummyTokens);

        // Use reflection to set the private 'pointer' field to a known value.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        int initialPointer = 3;
        pointerField.setInt(parser, initialPointer);

        // Act: invoke the package‑private method advanceTokenPointer().
        parser.advanceTokenPointer();

        // Assert: the pointer should have been incremented by exactly one.
        int afterFirstCall = pointerField.getInt(parser);
        assertEquals("Pointer should be incremented by 1 after first call",
                initialPointer + 1, afterFirstCall);

        // Act again to ensure repeated calls keep incrementing.
        parser.advanceTokenPointer();

        // Assert the second increment.
        int afterSecondCall = pointerField.getInt(parser);
        assertEquals("Pointer should be incremented by 1 again on second call",
                initialPointer + 2, afterSecondCall);
    }
}
