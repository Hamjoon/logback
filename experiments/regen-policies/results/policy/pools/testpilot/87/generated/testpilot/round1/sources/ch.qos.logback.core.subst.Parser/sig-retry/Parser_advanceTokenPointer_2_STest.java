package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link Parser#advanceTokenPointer()}.
 */
public class Parser_advanceTokenPointer_2_STest {

    @Test
    public void testAdvanceTokenPointer() throws Exception {
        // ---- Test with a non‑empty pattern ------------------------------------
        List<Token> tokenList = new Tokenizer("abc").tokenize();
        Parser parser = new Parser(tokenList);

        // First advance: should read the literal token "abc"
        parser.advanceTokenPointer();
        int tokenAfterFirstAdvance = getTokenViaReflection(parser);
        assertEquals("First token should be a literal token",
                Token.LITERAL_TOKEN, tokenAfterFirstAdvance);

        // Second advance: we have reached the end of the input, token must be EOF
        parser.advanceTokenPointer();
        int tokenAfterSecondAdvance = getTokenViaReflection(parser);
        assertEquals("After consuming the literal, token must be EOF",
                Token.EOF_TOKEN, tokenAfterSecondAdvance);

        // ---- Test with an empty pattern ---------------------------------------
        List<Token> emptyTokenList = new Tokenizer("").tokenize();
        Parser emptyParser = new Parser(emptyTokenList);

        // Directly advance: there is nothing to read, token must be EOF
        emptyParser.advanceTokenPointer();
        int tokenEmpty = getTokenViaReflection(emptyParser);
        assertEquals("Empty pattern must yield EOF token immediately",
                Token.EOF_TOKEN, tokenEmpty);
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
