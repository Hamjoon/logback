package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Parser_getNextToken_9_SBTest {

    @Test
    public void testGetNextToken() throws Exception {
        // A simple literal pattern – it should produce exactly one token.
        Parser parser = new Parser("abc");
        // Trigger the parsing so that the internal token list is populated.
        parser.parse();

        // First call should return the only token.
        Object first = parser.getNextToken();
        assertNotNull("First token should not be null", first);

        // Use reflection to obtain the token type (the Token class is package‑private).
        Method getTypeMethod = first.getClass().getMethod("getType");
        int actualType = (int) getTypeMethod.invoke(first);

        // The token type for a literal is LITERAL_TOKEN (value 0 in Logback source).
        // LITERAL_TOKEN is also package‑private, so we read it via reflection.
        Field literalTokenField = Parser.class.getDeclaredField("LITERAL_TOKEN");
        literalTokenField.setAccessible(true);
        int expectedType = (int) literalTokenField.get(null);

        assertEquals("Token type should be LITERAL_TOKEN", expectedType, actualType);

        // Subsequent call should return null because the token list is exhausted.
        Object second = parser.getNextToken();
        assertNull("Second token should be null after list is exhausted", second);
    }
}
