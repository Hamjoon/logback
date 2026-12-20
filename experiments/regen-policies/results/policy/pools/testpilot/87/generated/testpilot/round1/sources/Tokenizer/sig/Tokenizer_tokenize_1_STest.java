package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Tokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // a simple pattern without any substitution markers
        Tokenizer tokenizer = new Tokenizer("abc");
        List<Tokenizer.Token> tokens = tokenizer.tokenize();

        // we expect exactly one token representing the literal text
        assertThat(tokens, hasSize(1));

        Tokenizer.Token token = tokens.get(0);
        // the token type should be LITERAL (the enum name used by Logback)
        assertEquals(Tokenizer.Token.Type.LITERAL, token.getType());
        // and its value must be the original string
        assertEquals("abc", token.getValue());
    }
}
