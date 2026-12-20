package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.Token.Type;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_STest {

    @Test
    public void testEmitOptionToken() {
        // Prepare a token list that will receive the emitted token
        List<Token> tokenList = new ArrayList<>();

        // Prepare an option list with two distinct options
        List<String> optionList = new ArrayList<>();
        optionList.add("firstOption");
        optionList.add("secondOption");

        // OptionTokenizer is package‑private, but the test lives in the same package,
        // so we can instantiate it directly.
        OptionTokenizer tokenizer = new OptionTokenizer();

        // Call the method under test.
        tokenizer.emitOptionToken(tokenList, optionList);

        // Verify that exactly one token has been emitted
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        // Retrieve the emitted token
        Token emitted = tokenList.get(0);

        // The token type must be OPTION
        assertEquals("Token type must be OPTION", Type.OPTION, emitted.getType());

        // The token value must be the two options concatenated with a comma
        String expectedValue = "firstOption" + CoreConstants.COMMA_SEPARATOR + "secondOption";
        assertEquals("Token value must be the concatenated options", expectedValue, emitted.getValue());

        // After emission the option list must be cleared
        assertTrue("Option list must be cleared after emission", optionList.isEmpty());
    }
}
