package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link TokenStream#tokenize()}.
 */
public class TokenStream_tokenize_1_STest {

    @Test
    public void testTokenize() throws Exception {
        // A simple pattern that contains no conversion specifiers.
        String pattern = "Hello World";

        // Use the regular (non‑restricted) escape util – it does not alter the pattern.
        IEscapeUtil escapeUtil = new RegularEscapeUtil();

        // Create the TokenStream and invoke tokenize().
        TokenStream tokenStream = new TokenStream(pattern, escapeUtil);
        // In recent Logback versions Token is a top‑level class, not an inner class of TokenStream.
        List<Token> tokens = tokenStream.tokenize();

        // The pattern should be tokenised into a single literal token.
        assertThat("Exactly one token should be produced", tokens, Matchers.hasSize(1));

        Token token = tokens.get(0);

        // Access the internal fields via reflection to avoid compile‑time coupling
        // to the exact accessor names (the real Token class may expose getters or fields).
        int type = (int) token.getClass().getField("type").get(token);
        String value = (String) token.getClass().getField("value").get(token);

        // Verify that the token is a literal and that its value matches the original pattern.
        assertEquals("Token type should be LITERAL", Token.LITERAL, type);
        assertEquals("Token value should equal the original pattern", pattern, value);
    }
}
