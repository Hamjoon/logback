package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link Parser#getNextToken()}.
 *
 * The original test accessed {@code Parser.Token} directly, but in the
 * version of Logback used for this kata the {@code Token} class is not
 * public.  To keep the test functional we use reflection to obtain the
 * token type constants and to read the {@code type} and {@code value}
 * fields of the token instances returned by {@code getNextToken()}.
 */
public class Parser_getNextToken_9_STest {

    // Helper to extract the token type and value via reflection
    private static class TokenInfo {
        final int type;
        final String value;

        TokenInfo(Object token, Field typeField, Field valueField) throws IllegalAccessException {
            this.type = (int) typeField.get(token);
            this.value = (String) valueField.get(token);
        }
    }

    @Test
    public void testGetNextToken() throws Exception {
        // Pattern contains a literal followed by a simple converter (%msg)
        Parser parser = new Parser("abc%msg");

        // Load the (possibly non‑public) inner Token class via reflection
        Class<?> tokenClass = Class.forName("ch.qos.logback.core.pattern.parser.Parser$Token");

        // Access the static type constants
        int LITERAL = tokenClass.getDeclaredField("LITERAL").getInt(null);
        int START_CONVERTER = tokenClass.getDeclaredField("START_CONVERTER").getInt(null);
        int EOF = tokenClass.getDeclaredField("EOF").getInt(null);

        // Access the instance fields (they may be package‑private)
        Field typeField = tokenClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Field valueField = tokenClass.getDeclaredField("value");
        valueField.setAccessible(true);

        // ---- First token: literal "abc" ------------------------------------
        Object rawToken = parser.getNextToken();
        assertNotNull("First token must not be null", rawToken);
        TokenInfo token = new TokenInfo(rawToken, typeField, valueField);
        assertEquals("First token type should be LITERAL", LITERAL, token.type);
        assertEquals("First token value should be the literal text", "abc", token.value);

        // ---- Second token: start of a converter ('%') ----------------------
        rawToken = parser.getNextToken();
        assertNotNull("Second token must not be null", rawToken);
        token = new TokenInfo(rawToken, typeField, valueField);
        assertEquals("Second token type should be START_CONVERTER", START_CONVERTER, token.type);
        assertEquals("Second token value should be the percent sign", "%", token.value);

        // ---- Third token: converter identifier "msg" -----------------------
        rawToken = parser.getNextToken();
        assertNotNull("Third token must not be null", rawToken);
        token = new TokenInfo(rawToken, typeField, valueField);
        // In the parser implementation the identifier is returned as a LITERAL token
        assertEquals("Third token type should be LITERAL (converter name)", LITERAL, token.type);
        assertEquals("Third token value should be the converter name", "msg", token.value);

        // ---- Fourth token: EOF ---------------------------------------------
        rawToken = parser.getNextToken();
        assertNotNull("EOF token must not be null", rawToken);
        token = new TokenInfo(rawToken, typeField, valueField);
        assertEquals("EOF token type should be EOF", EOF, token.type);
        // EOF token's value is typically null or empty; we just verify it's not a literal
        assertTrue("EOF token should not carry a value", token.value == null || token.value.isEmpty());
    }
}
