package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 * The method is package‑private, so we invoke it via reflection.
 * The test verifies that the token pointer is incremented correctly
 * and that it never moves past the last token.
 */
public class Parser_advanceTokenPointer_11_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a parser with a simple pattern that yields a few tokens.
        Parser parser = new Parser("%msg%n");

        // Access the private fields we need.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.List<?> tokenList = (java.util.List<?>) tokenListField.get(parser);
        int tokenCount = tokenList.size();

        Field tokenPointerField = Parser.class.getDeclaredField("tokenPointer");
        tokenPointerField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Normal increment: start at 0, advance once → should be 1.
        // -----------------------------------------------------------------
        tokenPointerField.setInt(parser, 0);
        Method advanceMethod = Parser.class.getDeclaredMethod("advanceTokenPointer");
        advanceMethod.setAccessible(true);
        advanceMethod.invoke(parser);
        int pointerAfterFirstAdvance = tokenPointerField.getInt(parser);
        assertEquals("Token pointer should increment from 0 to 1", 1, pointerAfterFirstAdvance);

        // -----------------------------------------------------------------
        // 2. Boundary condition: set pointer to last index, advance → should stay at last.
        // -----------------------------------------------------------------
        int lastIndex = tokenCount - 1;
        tokenPointerField.setInt(parser, lastIndex);
        advanceMethod.invoke(parser);
        int pointerAfterBoundaryAdvance = tokenPointerField.getInt(parser);
        assertEquals("Token pointer must not move past the last token", lastIndex, pointerAfterBoundaryAdvance);
    }
}
