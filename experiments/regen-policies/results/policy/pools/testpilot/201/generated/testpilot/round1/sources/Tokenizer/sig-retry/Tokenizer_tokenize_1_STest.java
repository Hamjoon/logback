package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class Tokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws Exception {
        // Input containing a literal part, a start token, a variable name and an end token,
        // followed by another literal part.
        String pattern = "abc${var}def";

        Tokenizer tokenizer = new Tokenizer(pattern);
        // The concrete token type is not part of the public API, therefore we treat the
        // returned objects as generic objects and inspect their fields via reflection.
        List<?> tokens = tokenizer.tokenize();

        // Expected token sequence:
        // 0 : LITERAL  "abc"
        // 1 : START    "${"
        // 2 : LITERAL  "var"
        // 3 : END      "}"
        // 4 : LITERAL  "def"
        assertEquals("Unexpected number of tokens", 5, tokens.size());

        // token 0 – leading literal
        Object t0 = tokens.get(0);
        assertEquals("LITERAL", getEnumName(t0, "type"));
        assertEquals("abc", getStringValue(t0, "value"));

        // token 1 – start of a substitution
        Object t1 = tokens.get(1);
        assertEquals("START", getEnumName(t1, "type"));
        assertEquals("${", getStringValue(t1, "value"));

        // token 2 – the variable name
        Object t2 = tokens.get(2);
        assertEquals("LITERAL", getEnumName(t2, "type"));
        assertEquals("var", getStringValue(t2, "value"));

        // token 3 – end of a substitution
        Object t3 = tokens.get(3);
        assertEquals("END", getEnumName(t3, "type"));
        assertEquals("}", getStringValue(t3, "value"));

        // token 4 – trailing literal
        Object t4 = tokens.get(4);
        assertEquals("LITERAL", getEnumName(t4, "type"));
        assertEquals("def", getStringValue(t4, "value"));
    }

    /**
     * Retrieves the {@code name()} of an enum field via reflection.
     */
    private static String getEnumName(Object token, String fieldName) throws Exception {
        Field f = token.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        Object enumValue = f.get(token);
        return enumValue != null ? enumValue.toString() : null;
    }

    /**
     * Retrieves the {@code String} value of a field via reflection.
     */
    private static String getStringValue(Object token, String fieldName) throws Exception {
        Field f = token.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (String) f.get(token);
    }
}
