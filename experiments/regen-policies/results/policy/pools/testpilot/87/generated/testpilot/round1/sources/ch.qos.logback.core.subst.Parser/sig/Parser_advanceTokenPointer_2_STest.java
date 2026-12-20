package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 */
public class Parser_advanceTokenPointer_2_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // ---- Test with a non‑empty pattern ------------------------------------
        Parser parser = new Parser("abc");

        // First advance: should read the literal token "abc"
        parser.advanceTokenPointer();
        int tokenAfterFirstAdvance = getTokenViaReflection(parser);
        assertEquals("First token should be a literal token",
                CoreConstants.LITERAL_TOKEN, tokenAfterFirstAdvance);

        // Second advance: we have reached the end of the input, token must be EOF
        parser.advanceTokenPointer();
        int tokenAfterSecondAdvance = getTokenViaReflection(parser);
        assertEquals("After consuming the literal, token must be EOF",
                CoreConstants.EOF_TOKEN, tokenAfterSecondAdvance);

        // ---- Test with an empty pattern ---------------------------------------
        Parser emptyParser = new Parser("");

        // Directly advance: there is nothing to read, token must be EOF
        emptyParser.advanceTokenPointer();
        int tokenEmpty = getTokenViaReflection(emptyParser);
        assertEquals("Empty pattern must yield EOF token immediately",
                CoreConstants.EOF_TOKEN, tokenEmpty);
    }

    /**
     * Helper that uses reflection to read the private {@code token} field of
     * {@link Parser}. This avoids depending on package‑private getters that may
     * change across Logback versions.
     */
    private int getTokenViaReflection(Parser parser) throws Exception {
        Field tokenField = Parser.class.getDeclaredField("token");
        tokenField.setAccessible(true);
        return (int) tokenField.get(parser);
    }
}
