package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream;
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
        // Prepare the OptionTokenizer instance
        OptionTokenizer optionTokenizer = new OptionTokenizer();

        // Create a real TokenStream (the content does not matter for this test)
        TokenStream tokenStream = new TokenStream("");

        // Inject the TokenStream into the OptionTokenizer via reflection
        Field tsField = OptionTokenizer.class.getDeclaredField("tokenStream");
        tsField.setAccessible(true);
        tsField.set(optionTokenizer, tokenStream);

        // Prepare the token list and option list
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("firstOption", "secondOption");

        // Call the method under test
        optionTokenizer.emitOptionToken(tokenList, optionList);

        // Verify that a token was added
        assertEquals("Exactly one token should be added", 1, tokenList.size());

        Token emittedToken = tokenList.get(0);

        // Verify token type is OPTION
        assertEquals("Token type should be OPTION",
                Token.OPTION, emittedToken.type);

        // Verify token value is the same option list we passed
        assertSame("Token value should be the same list instance passed in",
                optionList, emittedToken.value);

        // Verify that the tokenizer state was reset to LITERAL_STATE
        assertEquals("Tokenizer state should be reset to LITERAL_STATE",
                TokenizerState.LITERAL_STATE, tokenStream.state);
    }
}
