package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenStream_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Arrange: a simple pattern containing a literal, a conversion word and a line separator
        String pattern = "Hello %msg%n";
        IEscapeUtil escapeUtil = new RegularEscapeUtil(); // default escape handling
        TokenStream tokenStream = new TokenStream(pattern, escapeUtil);

        // Act: tokenize the pattern
        // Token is a top‑level class in the same package, not an inner class of TokenStream.
        List<Token> tokens = tokenStream.tokenize();

        // Assert: the token list is not null and not empty
        assertNotNull("Token list should not be null", tokens);
        assertThat("Token list should contain at least one token", tokens.size(), greaterThan(0));

        // Re‑assemble the pattern from the token values and verify it matches the original pattern
        StringBuilder rebuilt = new StringBuilder();
        for (Token token : tokens) {
            // each token should expose its textual value via getValue()
            rebuilt.append(token.getValue());
        }
        assertEquals("Re‑assembled pattern must equal the original pattern", pattern, rebuilt.toString());

        // Additionally, verify that the conversion word token is present and correctly identified
        boolean foundMsgConverter = false;
        for (Token token : tokens) {
            if ("%msg".equals(token.getValue())) {
                // The token type for a conversion word is CONVERTER (enum value may differ)
                // We only check that the value matches; type checking would depend on the exact enum name.
                foundMsgConverter = true;
                break;
            }
        }
        assertTrue("Pattern should contain a %msg conversion token", foundMsgConverter);
    }
}
