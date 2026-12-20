package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream.Token;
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
        // -----------------------------------------------------------------
        // Prepare the OptionTokenizer instance.
        // -----------------------------------------------------------------
        // OptionTokenizer expects a pattern string; an empty one is sufficient.
        OptionTokenizer tokenizer = new OptionTokenizer("");

        // -----------------------------------------------------------------
        // Create a dummy TokenStream and inject it into the tokenizer.
        // The method under test writes to this tokenStream's state field.
        // -----------------------------------------------------------------
        TokenStream dummyStream = new TokenStream("") {
            // No additional behaviour required.
        };
        // Initialise the state to a value that is *not* LITERAL_STATE so we can
        // verify that the method really changes it.
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        stateField.set(dummyStream, TokenizerState.ESCAPE_STATE); // any non‑LITERAL value

        // Inject the dummy stream into the tokenizer (the field is named
        // "tokenStream" in the source snippet).
        Field tokenStreamField = OptionTokenizer.class.getDeclaredField("tokenStream");
        tokenStreamField.setAccessible(true);
        tokenStreamField.set(tokenizer, dummyStream);

        // -----------------------------------------------------------------
        // Prepare the arguments for emitOptionToken.
        // -----------------------------------------------------------------
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("firstOption", "secondOption");

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        tokenizer.emitOptionToken(tokenList, optionList);

        // -----------------------------------------------------------------
        // Verify that a single token was added with the correct type and value.
        // -----------------------------------------------------------------
        assertEquals("Exactly one token should have been emitted", 1, tokenList.size());
        Token emitted = tokenList.get(0);
        assertEquals("Token type must be OPTION", Token.OPTION, emitted.type);
        assertEquals("Token value must be the original option list", optionList, emitted.value);

        // -----------------------------------------------------------------
        // Verify that the token stream state was reset to LITERAL_STATE.
        // -----------------------------------------------------------------
        TokenizerState resultingState = (TokenizerState) stateField.get(dummyStream);
        assertEquals("State must be reset to LITERAL_STATE after emitOptionToken",
                TokenizerState.LITERAL_STATE, resultingState);
    }
}
