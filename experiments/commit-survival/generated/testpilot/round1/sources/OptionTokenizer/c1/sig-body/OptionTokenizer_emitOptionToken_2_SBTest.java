package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_SBTest {

    @Test
    public void testEmitOptionToken() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a TokenStream instance (the real implementation expects a
        // pattern string – an empty one is sufficient for this test).
        // -----------------------------------------------------------------
        TokenStream tokenStream = new TokenStream("");

        // -----------------------------------------------------------------
        // Access the internal token list of the TokenStream via reflection.
        // -----------------------------------------------------------------
        Field tokenListField = TokenStream.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<TokenStream.Token> tokenList = (List<TokenStream.Token>) tokenListField.get(tokenStream);
        assertTrue("Token list should start empty", tokenList.isEmpty());

        // -----------------------------------------------------------------
        // Create the OptionTokenizer that will operate on the above stream.
        // -----------------------------------------------------------------
        OptionTokenizer optionTokenizer = new OptionTokenizer(tokenStream);

        // -----------------------------------------------------------------
        // Prepare a sample option list that will be emitted.
        // -----------------------------------------------------------------
        List<String> optionList = Arrays.asList("firstOption", "secondOption");

        // -----------------------------------------------------------------
        // Obtain the (package‑private) emitOptionToken method via reflection.
        // -----------------------------------------------------------------
        Method emitOptionTokenMethod = OptionTokenizer.class
                .getDeclaredMethod("emitOptionToken", List.class, List.class);
        emitOptionTokenMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // Invoke the method.
        // -----------------------------------------------------------------
        emitOptionTokenMethod.invoke(optionTokenizer, tokenList, optionList);

        // -----------------------------------------------------------------
        // Verify that a single token has been added.
        // -----------------------------------------------------------------
        assertEquals("Exactly one token must have been added", 1, tokenList.size());
        TokenStream.Token token = tokenList.get(0);

        // -----------------------------------------------------------------
        // Verify the token type is OPTION.
        // -----------------------------------------------------------------
        Field typeField = TokenStream.Token.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int tokenType = (int) typeField.get(token);
        // Token.OPTION is a public constant inside TokenStream.Token
        int OPTION_TYPE = (int) TokenStream.Token.class.getField("OPTION").get(null);
        assertEquals("Token type must be OPTION", OPTION_TYPE, tokenType);

        // -----------------------------------------------------------------
        // Verify the token value is the exact option list we passed.
        // -----------------------------------------------------------------
        Field valueField = TokenStream.Token.class.getDeclaredField("value");
        valueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> storedOptionList = (List<String>) valueField.get(token);
        assertEquals("Stored option list must match the supplied one",
                optionList, storedOptionList);

        // -----------------------------------------------------------------
        // Verify that the TokenStream state has been reset to LITERAL_STATE.
        // -----------------------------------------------------------------
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        TokenStream.TokenizerState state = (TokenStream.TokenizerState) stateField.get(tokenStream);
        assertEquals("State must be LITERAL_STATE after emitOptionToken",
                TokenStream.TokenizerState.LITERAL_STATE, state);
    }
}
