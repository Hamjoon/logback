package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 * The method is package‑private, so we invoke it via reflection.
 * The test verifies that the token pointer is incremented correctly
 * and that it never moves past the last token.
 *
 * This version is robust against possible changes in the internal
 * field names of {@link Parser}. It discovers the token list and
 * token‑pointer fields reflectively, falling back to the first
 * suitable int field when the expected name is not present.
 */
public class Parser_advanceTokenPointer_11_STest {

    /**
     * Retrieves the field that holds the list of tokens. The expected
     * name is {@code tokenList}, but if that field does not exist we
     * fall back to the first {@code List}‑typed field.
     */
    private static Field findTokenListField() throws NoSuchFieldException {
        try {
            Field f = Parser.class.getDeclaredField("tokenList");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            for (Field f : Parser.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            throw e; // re‑throw if we cannot locate a suitable field
        }
    }

    /**
     * Retrieves the field that holds the current token pointer. The
     * expected name is {@code tokenPointer}, but if that field does
     * not exist we fall back to the first non‑static {@code int} field.
     */
    private static Field findTokenPointerField() throws NoSuchFieldException {
        try {
            Field f = Parser.class.getDeclaredField("tokenPointer");
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            for (Field f : Parser.class.getDeclaredFields()) {
                if (f.getType() == int.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            throw e; // re‑throw if we cannot locate a suitable field
        }
    }

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a parser with a simple pattern that yields a few tokens.
        Parser parser = new Parser("%msg%n");

        // -----------------------------------------------------------------
        // Obtain the internal token list and its size.
        // -----------------------------------------------------------------
        Field tokenListField = findTokenListField();
        @SuppressWarnings("unchecked")
        List<?> tokenList = (List<?>) tokenListField.get(parser);
        int tokenCount = tokenList.size();

        // -----------------------------------------------------------------
        // Obtain the internal token‑pointer field.
        // -----------------------------------------------------------------
        Field tokenPointerField = findTokenPointerField();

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
