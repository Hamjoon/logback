package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class Tokenizer_tokenize_1_SBTest {

    /**
     * Verify that a pattern without any substitution markers is tokenised into a single
     * literal token whose value equals the original pattern.
     *
     * The {@link Tokenizer.Token} class is package‑private, therefore we use reflection
     * to inspect its {@code type} and {@code value} fields.
     */
    @Test
    public void testTokenize() throws Exception {
        // given – a pattern that contains no special characters
        String pattern = "simple literal text";

        // when – tokenising the pattern
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<?> tokens = tokenizer.tokenize();   // List<Token>

        // then – exactly one token must be produced
        assertEquals("Expected a single token for a plain literal pattern", 1, tokens.size());

        // obtain the (package‑private) Token instance
        Object token = tokens.get(0);
        Class<?> tokenClass = token.getClass();

        // the token type should be the literal token constant
        // Token.LITERAL_TOKEN is a public static final int defined inside Tokenizer.Token
        int literalTokenType = tokenClass.getField("LITERAL_TOKEN").getInt(null);
        int tokenType = (int) tokenClass.getMethod("getType").invoke(token);
        assertEquals("Token type should be LITERAL_TOKEN", literalTokenType, tokenType);

        // the token value must be identical to the original pattern
        String tokenValue = (String) tokenClass.getMethod("getValue").invoke(token);
        assertEquals("Token value should match the original pattern", pattern, tokenValue);
    }
}
