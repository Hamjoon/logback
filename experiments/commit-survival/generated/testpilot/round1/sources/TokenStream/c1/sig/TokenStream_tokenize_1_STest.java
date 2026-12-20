package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenStream_tokenize_1_STest {

    @Test
    public void testTokenize() throws ScanException {
        // a simple pattern containing a literal, a message converter and a newline converter
        String pattern = "Hello %msg%n";

        // TokenStream needs an escape util – RegularEscapeUtil works for the default case
        TokenStream tokenStream = new TokenStream(pattern, new RegularEscapeUtil());

        // invoke the method under test
        List<TokenStream.Token> tokens = tokenStream.tokenize();

        // we expect three tokens: literal, %msg converter, %n converter
        assertEquals("Unexpected number of tokens", 3, tokens.size());

        // first token – literal text
        TokenStream.Token t0 = tokens.get(0);
        assertEquals("First token should be a literal", TokenStream.Token.Type.LITERAL, t0.getType());
        assertEquals("Literal value is wrong", "Hello ", t0.getValue());

        // second token – %msg converter
        TokenStream.Token t1 = tokens.get(1);
        assertEquals("Second token should be a converter", TokenStream.Token.Type.CONVERTER, t1.getType());
        assertEquals("Converter value is wrong", "%msg", t1.getValue());

        // third token – %n (newline) converter
        TokenStream.Token t2 = tokens.get(2);
        assertEquals("Third token should be a converter", TokenStream.Token.Type.CONVERTER, t2.getType());
        assertEquals("Converter value is wrong", "%n", t2.getValue());
    }
}
