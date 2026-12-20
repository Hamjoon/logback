package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_tokenize_1_STest {

    @Test
    public void testTokenize() throws Exception {
        // Simple literal pattern – no conversion characters.
        TokenStream tokenStream = new TokenStream("abc", new RegularEscapeUtil());

        // Tokenize the pattern. The returned list contains package‑private Token objects,
        // so we treat it as a raw List and use reflection to inspect the elements.
        List<?> tokens = tokenStream.tokenize();

        // We expect exactly one token representing the literal text.
        assertEquals("There should be exactly one token", 1, tokens.size());

        Object token = tokens.get(0);

        // Use reflection to obtain the token's value.
        Method getValueMethod = token.getClass().getMethod("getValue");
        String tokenValue = (String) getValueMethod.invoke(token);

        // The token's value must be the original literal string.
        assertEquals("Token value should match the literal pattern", "abc", tokenValue);

        // (Optional) Verify that the token type is LITERAL if the constant is accessible.
        // This makes the test robust against future changes in token ordering.
        // If the constant is not visible, the above value check is sufficient.
        // Method getTypeMethod = token.getClass().getMethod("getType");
        // Object tokenType = getTypeMethod.invoke(token);
        // assertEquals(TokenStream.Token.LITERAL, tokenType);
    }
}
