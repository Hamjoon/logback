package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream;
import ch.qos.logback.core.pattern.parser.TokenStream.TokenizerState;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_SBTest {

    @Test
    public void testEmitOptionToken() throws Exception {
        // Prepare the TokenStream (the pattern content does not matter for this test)
        TokenStream tokenStream = new TokenStream("");

        // Create the OptionTokenizer using the constructor that accepts a TokenStream
        OptionTokenizer optionTokenizer = new OptionTokenizer(tokenStream);

        // Prepare the token list and option list
        List<Object> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("firstOption", "secondOption");

        // Call the method under test
        optionTokenizer.emitOptionToken(tokenList, optionList);

        // Verify that exactly one token was added
        assertEquals("Exactly one token should be added", 1, tokenList.size());

        // The token is an instance of the (package‑private) Token class.
        Object emittedToken = tokenList.get(0);
        Class<?> tokenClass = emittedToken.getClass();

        // ---- Verify token type ----
        Field typeField = tokenClass.getDeclaredField("type");
        typeField.setAccessible(true);
        Object typeValue = typeField.get(emittedToken);
        // The type is an enum; its name should be "OPTION"
        assertEquals("Token type should be OPTION", "OPTION", typeValue.toString());

        // ---- Verify token value ----
        Field valueField = tokenClass.getDeclaredField("value");
        valueField.setAccessible(true);
        Object value = valueField.get(emittedToken);
        // The value should be the same list instance we passed in
        assertSame("Token value should be the same list instance passed in",
                optionList, value);

        // ---- Verify tokenizer state reset ----
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        Object state = stateField.get(tokenStream);
        assertEquals("Tokenizer state should be reset to LITERAL_STATE",
                TokenizerState.LITERAL_STATE, state);
    }
}
