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

        // let the TokenStream parse the whole pattern – it will internally use OptionTokenizer
        List<TokenStream.Token> tokens = tokenStream.tokenize();

        // locate the OPTION token produced for the option block
        TokenStream.Token optionToken = null;
        for (TokenStream.Token t : tokens) {
            if (t.getType() == TokenStream.Token.Type.OPTION) {
                optionToken = t;
                break;
            }
        }

        // ------------------------------------------------------------
        // Verify the result
        // ------------------------------------------------------------
        assertNotNull("An OPTION token should have been emitted", optionToken);

        // the options list must contain the three expected values
        List<String> expectedOptions = new ArrayList<>();
        expectedOptions.add("opt1");   // raw option, trimmed
        expectedOptions.add("opt,2");  // single‑quoted, no trimming of inner spaces
        expectedOptions.add("opt3");   // double‑quoted, no trimming of inner spaces

        assertEquals("Option list does not match expected values",
                expectedOptions, optionToken.getOptions());
    }
}
