package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws Exception {
        // pattern that contains three options:
        // 1) a raw option (foo)
        // 2) a single‑quoted option that itself contains a comma (bar,baz)
        // 3) a double‑quoted option with an escaped double quote (qux"c)
        // The pattern must end with a right curly brace because the tokenizer
        // stops when it sees it.
        String pattern = "foo, 'bar,baz', \"qux\\\"c\"}";

        // --------------------------------------------------------------------
        // Build a TokenStream that the OptionTokenizer will read from.
        // --------------------------------------------------------------------
        TokenStream tokenStream = new TokenStream(pattern);

        // The tokenizer expects that the first character (the one we pass as
        // firstChar) has already been read from the pattern and that the
        // stream pointer points to the *next* character.
        // We therefore set the pointer to 1 (right after the first character
        // 'f') and also make sure the internal length field matches the
        // pattern length.
        setPrivateField(tokenStream, "pointer", 1);
        setPrivateField(tokenStream, "patternLength", pattern.length());

        // --------------------------------------------------------------------
        // Create the tokenizer and invoke it.
        // --------------------------------------------------------------------
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream);
        List<TokenStream.Token> tokenList = new ArrayList<>();

        // The first character of the pattern is 'f'.
        tokenizer.tokenize('f', tokenList);

        // --------------------------------------------------------------------
        // Verify the result.
        // --------------------------------------------------------------------
        assertEquals("Exactly one token must be produced", 1, tokenList.size());

        TokenStream.Token optionToken = tokenList.get(0);

        // The token type is private – we obtain it via reflection.
        Object tokenType = getPrivateField(optionToken, "type");
        // The enum constant name for an option token is "OPTION".
        assertEquals("Token type must be OPTION", "OPTION", tokenType.toString());

        // The option list is also private – retrieve it reflectively.
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) getPrivateField(optionToken, "optionList");

        // Expected options after tokenisation:
        //   * raw option is trimmed ("foo")
        //   * quoted option keeps the inner comma and does NOT trim whitespace
        //   * escaped quote inside the double‑quoted option is unescaped
        List<String> expected = new ArrayList<>();
        expected.add("foo");
        expected.add("bar,baz");
        expected.add("qux\"c");

        assertEquals("Option list size", expected.size(), options.size());
        assertEquals("Option list content", expected, options);
    }

    // ------------------------------------------------------------------------
    // Helper methods to read/write private fields via reflection.
    // ------------------------------------------------------------------------
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field getField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
