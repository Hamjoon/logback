package ch.qos.logback.core.pattern.parser;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Parser_advanceTokenPointer_11_STest {

    /**
     * This test verifies the contract of {@link Parser#advanceTokenPointer()}:
     * <ul>
     *   <li>the internal token pointer starts at {@code 0}</li>
     *   <li>each call increments the pointer by one while there are remaining tokens</li>
     *   <li>once the pointer reaches the size of the token list it never moves past it</li>
     * </ul>
     *
     * <p>The implementation of {@code Parser} has changed across Logback versions – the
     * private field that stores the pointer is called {@code tokenPointer} in older
     * releases and {@code pointer} in newer ones.  To keep the test version‑independent
     * we look for both names via reflection.</p>
     */
    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // Create a parser with a simple pattern that yields a few tokens.
        Parser parser = new Parser("%msg %level %logger");

        // --------------------------------------------------------------------
        // Obtain the private fields that hold the token pointer and the token list.
        // --------------------------------------------------------------------
        Field pointerField;
        try {
            // Logback 1.2.x and earlier
            pointerField = Parser.class.getDeclaredField("tokenPointer");
        } catch (NoSuchFieldException e) {
            // Logback 1.3.x / 1.4.x renamed the field to "pointer"
            pointerField = Parser.class.getDeclaredField("pointer");
        }
        pointerField.setAccessible(true);

        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);

        // --------------------------------------------------------------------
        // Retrieve the token list and its size.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<?> tokenList = (List<?>) tokenListField.get(parser);
        int tokenCount = tokenList.size();

        // --------------------------------------------------------------------
        // Verify the initial state of the pointer.
        // --------------------------------------------------------------------
        int initialPointer = (int) pointerField.get(parser);
        assertEquals("Initial token pointer should be 0", 0, initialPointer);

        // --------------------------------------------------------------------
        // Advance once and verify the pointer increments by one.
        // --------------------------------------------------------------------
        parser.advanceTokenPointer();
        int afterOneAdvance = (int) pointerField.get(parser);
        assertEquals("Token pointer should increment by one after first advance",
                initialPointer + 1, afterOneAdvance);

        // --------------------------------------------------------------------
        // Advance repeatedly until we reach (or exceed) the end of the token list.
        // --------------------------------------------------------------------
        while ((int) pointerField.get(parser) < tokenCount) {
            parser.advanceTokenPointer();
        }

        int pointerAtEnd = (int) pointerField.get(parser);
        assertEquals("Token pointer should equal token list size after exhausting tokens",
                tokenCount, pointerAtEnd);

        // --------------------------------------------------------------------
        // Further calls must not move the pointer beyond the list size.
        // --------------------------------------------------------------------
        parser.advanceTokenPointer();
        int pointerAfterExtraAdvance = (int) pointerField.get(parser);
        assertEquals("Token pointer must remain unchanged when already at the end",
                tokenCount, pointerAfterExtraAdvance);
    }
}
