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
        // -----------------------------------------------------------------
        // 1. Simple literal – the whole pattern should be returned as a single
        //    literal token.
        // -----------------------------------------------------------------
        Tokenizer literalTokenizer = new Tokenizer("hello");
        List<Tokenizer.Token> literalTokens = literalTokenizer.tokenize();

        // Expect exactly one token containing the whole string.
        assertThat(literalTokens, Matchers.hasSize(1));
        Tokenizer.Token literalToken = literalTokens.get(0);
        assertEquals("hello", literalToken.getValue());

        // -----------------------------------------------------------------
        // 2. Trailing dollar – according to the EOS handling in Tokenizer,
        //    a pattern consisting of a single '$' must be turned into a
        //    literal token that contains the dollar character.
        // -----------------------------------------------------------------
        Tokenizer trailingDollarTokenizer = new Tokenizer("$");
        List<Tokenizer.Token> trailingDollarTokens = trailingDollarTokenizer.tokenize();

        // Again we expect a single literal token, this time with "$".
        assertThat(trailingDollarTokens, Matchers.hasSize(1));
        Tokenizer.Token trailingDollarToken = trailingDollarTokens.get(0);
        assertEquals(String.valueOf(CoreConstants.DOLLAR), trailingDollarToken.getValue());
    }
}
