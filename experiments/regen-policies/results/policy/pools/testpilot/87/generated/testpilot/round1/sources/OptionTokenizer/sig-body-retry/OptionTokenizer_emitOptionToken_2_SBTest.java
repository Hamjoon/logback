package ch.qos.logback.core.pattern.parser;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_SBTest {

    @Test
    public void testEmitOptionToken() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a TokenStream instance – the pattern itself is irrelevant.
        // -----------------------------------------------------------------
        TokenStream tokenStream = new TokenStream("");

        // -----------------------------------------------------------------
        // Create the OptionTokenizer that will operate on the above stream.
        // -----------------------------------------------------------------
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream);

        // -----------------------------------------------------------------
        // Initialise the stream state to a non‑LITERAL value so we can verify
        // that emitOptionToken resets it.
        // -----------------------------------------------------------------
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        // Use START_STATE (any state other than LITERAL_STATE) as the initial value.
        stateField.set(tokenStream, TokenStream.TokenizerState.START_STATE);

        // -----------------------------------------------------------------
        // Prepare the arguments for emitOptionToken.
        // -----------------------------------------------------------------
        List<TokenStream.Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("firstOption", "secondOption");

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        tokenizer.emitOptionToken(tokenList, optionList);

        // -----------------------------------------------------------------
        // Verify that a single token was added with the correct type and value.
        // -----------------------------------------------------------------
        assertEquals("Exactly one token should have been emitted", 1, tokenList.size());
        TokenStream.Token emitted = tokenList.get(0);
        assertEquals("Token type must be OPTION",
                TokenStream.Token.Type.OPTION, emitted.getType());
        assertEquals("Token value must be the original option list",
                optionList, emitted.getValue());

        // -----------------------------------------------------------------
        // Verify that the token stream state was reset to LITERAL_STATE.
        // -----------------------------------------------------------------
        TokenStream.TokenizerState resultingState =
                (TokenStream.TokenizerState) stateField.get(tokenStream);
        assertEquals("State must be reset to LITERAL_STATE after emitOptionToken",
                TokenStream.TokenizerState.LITERAL_STATE, resultingState);
    }
}
