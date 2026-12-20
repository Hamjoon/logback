package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.OptionTokenizer;
import ch.qos.logback.core.pattern.parser.TokenStream.Token;
import ch.qos.logback.core.spi.ScanException;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionTokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // Simple literal without any special characters
        String pattern = "abc";
        OptionTokenizer tokenizer = new OptionTokenizer(pattern);
        List<Token> tokenList = new ArrayList<>();

        // The first character of the pattern is passed explicitly
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        // Expect exactly one token containing the whole literal
        assertEquals("Exactly one token should be produced", 1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals("Token value should match the input literal", "abc", token.getValue());

        // Now test that escaped characters are handled correctly.
        // The backslash should be removed and the escaped character kept.
        String escapedPattern = "a\\,b";
        OptionTokenizer escapedTokenizer = new OptionTokenizer(escapedPattern);
        List<Token> escapedTokenList = new ArrayList<>();

        escapedTokenizer.tokenize(escapedPattern.charAt(0), escapedTokenList);

        // Still a single token, but the escaped comma should be part of the value
        assertEquals("Escaped pattern should also produce one token", 1, escapedTokenList.size());
        Token escapedToken = escapedTokenList.get(0);
        assertEquals("Escaped comma should be unescaped in the token value", "a,b", escapedToken.getValue());
    }
}
