package ch.qos.logback.core.pattern.parser;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream;
import ch.qos.logback.core.pattern.parser.TokenStream.Token;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // a simple option string without any special characters
        String option = "abc";

        // TokenStream reads characters from the supplied string
        TokenStream tokenStream = new TokenStream(option);

        // OptionTokenizer works on the TokenStream
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream);

        // the list that will receive the tokens produced by tokenize(...)
        List<Token> tokenList = new ArrayList<>();

        // invoke the method under test – the first character of the option is passed explicitly
        tokenizer.tokenize(option.charAt(0), tokenList);

        // we expect exactly one token that represents the whole literal option
        assertEquals("Exactly one token should be produced", 1, tokenList.size());

        Token token = tokenList.get(0);

        // the token value must be the original option string
        assertEquals("Token value must match the option string", option, token.getValue());

        // the token type must be the literal token type defined in TokenStream
        assertEquals("Token type must be LITERAL",
                TokenStream.LITERAL, token.getType());
    }
}
