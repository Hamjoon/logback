package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws ScanException {
        // pattern containing an option block with raw, single‑quoted and double‑quoted values
        String pattern = "x{opt1, 'opt,2', \"opt3\"}";

        // create a TokenStream for the pattern
        TokenStream tokenStream = new TokenStream(pattern);

        // locate the opening brace and position the stream just after the first option character
        int bracePos = pattern.indexOf('{');
        int firstOptionPos = bracePos + 1;               // index of the first character after '{'
        char firstChar = pattern.charAt(firstOptionPos); // this will be passed to tokenize()

        // advance the internal pointer so that the tokenizer will start reading after firstChar
        tokenStream.pointer = firstOptionPos + 1; // points to the character following firstChar

        // prepare a list that will receive the produced token(s)
        List<TokenStream.Token> tokenList = new ArrayList<>();

        // invoke the OptionTokenizer
        TokenStream.OptionTokenizer optionTokenizer = tokenStream.new OptionTokenizer();
        optionTokenizer.tokenize(firstChar, tokenList);

        // ------------------------------------------------------------
        // Verify the result
        // ------------------------------------------------------------
        // exactly one token must have been produced
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        TokenStream.Token token = tokenList.get(0);

        // the token type must be OPTION
        assertEquals("Token type must be OPTION",
                TokenStream.Token.Type.OPTION, token.getType());

        // the options list must contain the three expected values
        List<String> expectedOptions = new ArrayList<>();
        expectedOptions.add("opt1");   // raw option, trimmed
        expectedOptions.add("opt,2");  // single‑quoted, no trimming of inner spaces
        expectedOptions.add("opt3");   // double‑quoted, no trimming of inner spaces

        assertEquals("Option list does not match expected values",
                expectedOptions, token.getOptions());
    }
}
