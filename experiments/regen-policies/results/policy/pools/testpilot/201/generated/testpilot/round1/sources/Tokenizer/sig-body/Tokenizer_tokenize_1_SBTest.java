package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Tokenizer#tokenize()}.
 */
public class Tokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws ScanException {
        // A pattern without any substitution should be returned as a single literal token.
        String pattern = "simpleLiteral";
        Tokenizer tokenizer = new Tokenizer(pattern);

        List<Tokenizer.Token> tokens = tokenizer.tokenize();

        // Verify that exactly one token is produced.
        assertThat(tokens, Matchers.hasSize(1));

        Tokenizer.Token token = tokens.get(0);

        // The token must be of type LITERAL and contain the original pattern.
        assertEquals(Tokenizer.Token.Type.LITERAL, token.type);
        assertEquals(pattern, token.value);
    }
}
