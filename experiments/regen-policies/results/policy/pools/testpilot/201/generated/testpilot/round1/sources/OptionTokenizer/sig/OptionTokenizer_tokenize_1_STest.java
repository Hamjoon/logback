package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.Scanner;
import ch.qos.logback.core.pattern.parser.TokenStream;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Input that represents a single literal option: "foo"
        String option = "foo";

        // Create a scanner over the option string
        Scanner scanner = new Scanner(option);

        // OptionTokenizer needs the scanner (and uses the default escape util)
        OptionTokenizer tokenizer = new OptionTokenizer(scanner);

        // Prepare the token list that will receive the result
        List<TokenStream.Token> tokenList = new ArrayList<>();

        // The caller of tokenize() reads the first character and passes it in.
        // Here we mimic that contract.
        char firstChar = scanner.next(); // should be 'f'

        // Perform tokenisation
        tokenizer.tokenize(firstChar, tokenList);

        // Verify that exactly one token was produced
        assertEquals("Exactly one token should be produced", 1, tokenList.size());

        TokenStream.Token token = tokenList.get(0);

        // The token type for a plain literal should be LITERAL
        assertEquals("Token type should be LITERAL",
                TokenStream.Token.Type.LITERAL, token.type);

        // The token value should match the original option string
        assertEquals("Token value should match the input literal", option, token.value);
    }
}
