package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Tokenizer#tokenize()}.
 *
 * The original test accessed the inner {@code Tokenizer.Token} class directly,
 * which is not part of the public API and therefore is not visible when the
 * test is compiled against the public signatures.  This version uses reflection
 * to inspect the returned token objects without depending on the visibility of
 * the inner class.
 */
public class Tokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws Exception {
        // A pattern without any substitution should be returned as a single literal token.
        String pattern = "simpleLiteral";
        Tokenizer tokenizer = new Tokenizer(pattern);

        // The tokenize method returns a list of token objects.
        List<?> tokens = tokenizer.tokenize();

        // Verify that exactly one token is produced.
        assertThat(tokens, Matchers.hasSize(1));

        Object token = tokens.get(0);
        Class<?> tokenClass = token.getClass();

        // Access the (possibly non‑public) fields via reflection.
        java.lang.reflect.Field typeField = tokenClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Object type = typeField.get(token);

        java.lang.reflect.Field valueField = tokenClass.getDeclaredField("value");
        valueField.setAccessible(true);
        Object value = valueField.get(token);

        // The type field is an enum; its name should be LITERAL.
        assertEquals("LITERAL", type.toString());

        // The value field must contain the original pattern.
        assertEquals(pattern, value);
    }
}
