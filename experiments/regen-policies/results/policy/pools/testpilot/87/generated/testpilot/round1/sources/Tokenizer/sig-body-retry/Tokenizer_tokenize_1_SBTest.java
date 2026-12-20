package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class Tokenizer_tokenize_1_SBTest {

    /**
     * Helper that extracts a field value via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testTokenize() throws Exception {
        // 1. Simple literal pattern – should yield a single LITERAL token
        Tokenizer literalTokenizer = new Tokenizer("abc");
        List<?> literalTokens = literalTokenizer.tokenize();

        assertEquals("Expected exactly one token for a pure literal pattern", 1, literalTokens.size());
        Object literalToken = literalTokens.get(0);
        int literalType = (int) getField(literalToken, "type");
        String literalValue = (String) getField(literalToken, "value");

        assertEquals("Token type should be LITERAL_TOKEN", Tokenizer.LITERAL_TOKEN, literalType);
        assertEquals("Token value should match the input literal", "abc", literalValue);

        // 2. Mixed pattern with a variable – should yield literal, start, and literal tokens
        Tokenizer mixedTokenizer = new Tokenizer("x${y}z");
        List<?> mixedTokens = mixedTokenizer.tokenize();

        assertEquals("Expected three tokens for pattern with a variable", 3, mixedTokens.size());

        Object first = mixedTokens.get(0);
        int firstType = (int) getField(first, "type");
        String firstValue = (String) getField(first, "value");
        assertEquals("First token must be a literal", Tokenizer.LITERAL_TOKEN, firstType);
        assertEquals("First token value", "x", firstValue);

        Object second = mixedTokens.get(1);
        int secondType = (int) getField(second, "type");
        String secondValue = (String) getField(second, "value");
        assertEquals("Second token must be a start token (variable)", Tokenizer.START_TOKEN, secondType);
        assertEquals("Second token value (variable name)", "y", secondValue);

        Object third = mixedTokens.get(2);
        int thirdType = (int) getField(third, "type");
        String thirdValue = (String) getField(third, "value");
        assertEquals("Third token must be a literal", Tokenizer.LITERAL_TOKEN, thirdType);
        assertEquals("Third token value", "z", thirdValue);

        // 3. Edge case – trailing '$' should be treated as a literal according to LOGBACK-1149
        Tokenizer trailingDollarTokenizer = new Tokenizer("foo$");
        List<?> trailingTokens = trailingDollarTokenizer.tokenize();

        assertEquals("Trailing '$' should result in a single literal token", 1, trailingTokens.size());
        Object trailing = trailingTokens.get(0);
        int trailingType = (int) getField(trailing, "type");
        String trailingValue = (String) getField(trailing, "value");
        assertEquals("Token type should be LITERAL_TOKEN", Tokenizer.LITERAL_TOKEN, trailingType);
        assertEquals("Token value should contain the trailing dollar sign",
                "foo" + CoreConstants.DOLLAR, trailingValue);
    }
}
