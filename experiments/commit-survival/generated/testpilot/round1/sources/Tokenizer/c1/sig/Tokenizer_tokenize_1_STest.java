package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests for {@link Tokenizer#tokenize()}.
 */
public class Tokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Input containing plain text and a substitution variable.
        final String pattern = "abc" + CoreConstants.LEFT_BRACE + "def" + CoreConstants.RIGHT_BRACE + "ghi";

        // Create the tokenizer and obtain the token list.
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Tokenizer.Token> tokens = tokenizer.tokenize();

        // Basic sanity checks.
        assertNotNull("Token list must not be null", tokens);
        assertFalse("Token list must contain at least one token", tokens.isEmpty());

        // Re‑assemble the original pattern from the token values.
        String rebuilt = tokens.stream()
                               .map(Tokenizer.Token::getValue)
                               .collect(Collectors.joining());

        // The rebuilt string must be identical to the original pattern.
        assertEquals("Re‑assembled string must match the original pattern", pattern, rebuilt);

        // Verify that the token list contains the expected number of tokens:
        //   1. literal "abc"
        //   2. start token "${"
        //   3. literal "def"
        //   4. end token "}"
        //   5. literal "ghi"
        // The exact token type constants are internal, but we can infer the count.
        assertThat("Token count for pattern with one variable", tokens, Matchers.hasSize(5));

        // Optional: check the values of the first and last tokens to ensure they are literals.
        assertEquals("First token should be the leading literal", "abc", tokens.get(0).getValue());
        assertEquals("Last token should be the trailing literal", "ghi", tokens.get(4).getValue());
    }
}
