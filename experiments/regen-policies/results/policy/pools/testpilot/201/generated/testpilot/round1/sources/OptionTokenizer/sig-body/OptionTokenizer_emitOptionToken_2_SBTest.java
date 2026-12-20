package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream;
import ch.qos.logback.core.pattern.parser.TokenStream.Token;
import ch.qos.logback.core.pattern.parser.TokenStream.TokenizerState;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_SBTest {

    @Test
    public void testEmitOptionToken() throws Exception {
        // Prepare a TokenStream whose state we can observe.
        TokenStream tokenStream = new TokenStream();
        // Put the stream in a non‑literal state to ensure the method changes it.
        tokenStream.state = TokenizerState.OPTION_STATE;

        // Create an OptionTokenizer instance (no public constructor in the real class,
        // so we instantiate it via reflection).
        OptionTokenizer tokenizer = (OptionTokenizer) 
                OptionTokenizer.class.getDeclaredConstructor().newInstance();

        // Inject the tokenStream into the tokenizer (the field is package‑private).
        Field tsField = OptionTokenizer.class.getDeclaredField("tokenStream");
        tsField.setAccessible(true);
        tsField.set(tokenizer, tokenStream);

        // Prepare the arguments for emitOptionToken.
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("firstOption", "secondOption");

        // Obtain the package‑private method emitOptionToken.
        Method emitMethod = OptionTokenizer.class
                .getDeclaredMethod("emitOptionToken", List.class, List.class);
        emitMethod.setAccessible(true);

        // Invoke the method.
        emitMethod.invoke(tokenizer, tokenList, optionList);

        // ---- Assertions -------------------------------------------------------
        // 1. The token list must contain exactly one token.
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        // 2. The token must be of type OPTION and carry the original option list.
        Token emitted = tokenList.get(0);
        assertEquals("Token type must be OPTION", Token.OPTION, emitted.type);
        assertSame("Token value must be the same option list instance", optionList, emitted.value);

        // 3. The token stream state must have been reset to LITERAL_STATE.
        assertEquals("Token stream state must be LITERAL_STATE after emission",
                TokenizerState.LITERAL_STATE, tokenStream.state);
    }
}
