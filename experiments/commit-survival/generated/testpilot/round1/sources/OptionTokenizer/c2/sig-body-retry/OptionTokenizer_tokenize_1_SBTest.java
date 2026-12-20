package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws Exception {
        // pattern that mimics the content after an opening '{'
        // it contains raw, single‑quoted, double‑quoted and raw tokens,
        // and ends with a closing curly brace.
        String pattern = "foo, 'bar,baz', \"qux\", quux}";

        // Create a TokenStream instance – the constructor already
        // initialises most of the required fields.
        TokenStream tokenStream = new TokenStream("placeholder");

        // -----------------------------------------------------------------
        // Initialise the private fields of TokenStream so that the
        // OptionTokenizer sees a consistent internal state.
        // -----------------------------------------------------------------
        // pattern
        Field patternField = TokenStream.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(tokenStream, pattern);

        // patternLength
        Field lengthField = TokenStream.class.getDeclaredField("patternLength");
        lengthField.setAccessible(true);
        lengthField.setInt(tokenStream, pattern.length());

        // pointer – points to the character *after* the first one that we
        // will pass as the `firstChar` argument.
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(tokenStream, 1); // firstChar is at index 0

        // escapeUtil – required for handling escaped quote characters
        Field escapeUtilField = TokenStream.class.getDeclaredField("escapeUtil");
        escapeUtilField.setAccessible(true);
        escapeUtilField.set(tokenStream, new AsIsEscapeUtil());

        // -----------------------------------------------------------------
        // Prepare the token list that will receive the OPTION token.
        // -----------------------------------------------------------------
        List<TokenStream.Token> tokenList = new ArrayList<>();

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        char firstChar = pattern.charAt(0); // 'f' from "foo"
        // The tokenizeOption method is package‑private; being in the same
        // package we can call it directly.
        tokenStream.tokenizeOption(firstChar, tokenList);

        // -----------------------------------------------------------------
        // Verify the result.
        // -----------------------------------------------------------------
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        TokenStream.Token optionToken = tokenList.get(0);
        List<String> actualOptions = optionToken.getOptionList();

        // Expected option list:
        // 1. raw token "foo" (trimmed)
        // 2. single‑quoted token "bar,baz" (preserves inner comma, no trim)
        // 3. double‑quoted token "qux"
        // 4. raw token "quux"
        List<String> expectedOptions = new ArrayList<>();
        expectedOptions.add("foo");
        expectedOptions.add("bar,baz");
        expectedOptions.add("qux");
        expectedOptions.add("quux");

        assertEquals("Option list does not match expected values", expectedOptions, actualOptions);
    }
}
