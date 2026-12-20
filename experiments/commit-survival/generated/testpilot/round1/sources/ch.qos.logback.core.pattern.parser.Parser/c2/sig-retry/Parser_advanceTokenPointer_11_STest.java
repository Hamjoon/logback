package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 * The test uses reflection to inspect the internal {@code tokenPointer}
 * and {@code tokenList} fields because they are package‑private (or may have
 * different names in different Logback versions).
 */
public class Parser_advanceTokenPointer_11_STest {

    /**
     * Retrieves the {@code tokenPointer} field from {@link Parser}.  The field name
     * has changed between Logback versions (e.g. {@code tokenPointer} vs {@code pointer}),
     * so we try a few alternatives before giving up.
     */
    private static Field getTokenPointerField() throws NoSuchFieldException {
        try {
            return Parser.class.getDeclaredField("tokenPointer");
        } catch (NoSuchFieldException e) {
            // older Logback versions used the name "pointer"
            return Parser.class.getDeclaredField("pointer");
        }
    }

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a parser with a simple pattern that yields several tokens.
        Parser parser = new Parser("%msg%n%date{HH:mm:ss}");

        // --------------------------------------------------------------------
        // Access the token list (field name has been stable across versions)
        // --------------------------------------------------------------------
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> tokenList = (List<?>) tokenListField.get(parser);
        assertNotNull("tokenList should not be null", tokenList);
        assertFalse("tokenList should contain at least one token", tokenList.isEmpty());

        // --------------------------------------------------------------------
        // Access the token pointer field (handle possible name differences)
        // --------------------------------------------------------------------
        Field tokenPointerField = getTokenPointerField();
        tokenPointerField.setAccessible(true);
        int initialPointer = (int) tokenPointerField.get(parser);

        // The parser should start with the pointer at the first token (0) or -1.
        // Both are acceptable – we only require that it is non‑negative or -1.
        assertTrue("Initial token pointer should be non‑negative or -1",
                initialPointer >= -1);

        // --------------------------------------------------------------
        // Advance once and verify that the pointer increased by one.
        // --------------------------------------------------------------
        parser.advanceTokenPointer();
        int afterFirstAdvance = (int) tokenPointerField.get(parser);
        assertEquals("Token pointer should increase by one after first advance",
                initialPointer + 1, afterFirstAdvance);

        // --------------------------------------------------------------
        // Advance repeatedly until we run past the last token.
        // --------------------------------------------------------------
        int size = tokenList.size();
        while ((int) tokenPointerField.get(parser) < size) {
            parser.advanceTokenPointer();
        }

        // After moving past the last token the pointer should be equal to the size of the list.
        int finalPointer = (int) tokenPointerField.get(parser);
        assertEquals("After advancing past the end, token pointer should equal token list size",
                size, finalPointer);
    }
}
