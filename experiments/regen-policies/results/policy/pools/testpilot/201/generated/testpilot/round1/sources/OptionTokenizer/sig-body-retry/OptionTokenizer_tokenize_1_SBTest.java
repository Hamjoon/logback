package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionTokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws Exception {
        // pattern that would appear after the opening '{' of an option token.
        // The closing brace must be present.
        String pattern = "option1,option2}";

        // Create a TokenStream – this is the outer class that holds the parsing state.
        TokenStream tokenStream = new TokenStream(pattern);

        // The tokenizer expects that the first character (pattern.charAt(0)) has already
        // been read and that the stream pointer points to the *next* character.
        // We therefore advance the internal pointer to 1 via reflection.
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(tokenStream, 1); // point to the character after the first one

        // --------------------------------------------------------------------
        // Obtain the private inner class OptionTokenizer via reflection
        // --------------------------------------------------------------------
        Class<?> optionTokenizerClass = null;
        for (Class<?> c : TokenStream.class.getDeclaredClasses()) {
            if ("OptionTokenizer".equals(c.getSimpleName())) {
                optionTokenizerClass = c;
                break;
            }
        }
        assertNotNull("OptionTokenizer class should be present", optionTokenizerClass);
        optionTokenizerClass.setAccessible(true);

        // OptionTokenizer is a non‑static inner class, therefore its constructor
        // receives the outer TokenStream instance as the first argument.
        Constructor<?> ctor = optionTokenizerClass.getDeclaredConstructor(TokenStream.class);
        ctor.setAccessible(true);
        Object optionTokenizer = ctor.newInstance(tokenStream);

        // --------------------------------------------------------------------
        // Prepare a list that will receive the emitted token.
        // --------------------------------------------------------------------
        List<Object> tokenList = new ArrayList<>();

        // --------------------------------------------------------------------
        // Invoke the private tokenize method.
        // --------------------------------------------------------------------
        Method tokenizeMethod = optionTokenizerClass.getDeclaredMethod(
                "tokenize", char.class, List.class);
        tokenizeMethod.setAccessible(true);
        tokenizeMethod.invoke(optionTokenizer, pattern.charAt(0), tokenList);

        // --------------------------------------------------------------------
        // Verify that exactly one token was emitted.
        // --------------------------------------------------------------------
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        // --------------------------------------------------------------------
        // Inspect the token (TokenStream.Token) via reflection.
        // --------------------------------------------------------------------
        Object token = tokenList.get(0);
        Class<?> tokenClass = token.getClass();

        // getType()
        Method getTypeMethod = tokenClass.getMethod("getType");
        Object typeEnum = getTypeMethod.invoke(token);
        // The enum constant name should be "OPTION"
        assertEquals("Token type should be OPTION", "OPTION", typeEnum.toString());

        // getValue()
        Method getValueMethod = tokenClass.getMethod("getValue");
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) getValueMethod.invoke(token);

        // --------------------------------------------------------------------
        // Assert the content of the option list.
        // --------------------------------------------------------------------
        assertThat("Option list should contain exactly two entries",
                options, contains("option1", "option2"));
    }
}
