package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class Tokenizer_tokenize_1_STest {

    @Test
    public void testTokenize() {
        // 1) Simple literal – the whole string should be returned as a single literal token
        try {
            Tokenizer literalTokenizer = new Tokenizer("Hello World");
            List<Tokenizer.Token> literalTokens = literalTokenizer.tokenize();

            assertEquals("Expected exactly one token for a pure literal", 1, literalTokens.size());
            Tokenizer.Token token0 = literalTokens.get(0);
            assertEquals("Literal token should contain the original text",
                    "Hello World", token0.getLiteral());

        } catch (ScanException e) {
            fail("Unexpected ScanException for simple literal: " + e.getMessage());
        }

        // 2) String containing a variable – should be split into three tokens:
        //    literal "Hello ", variable token with key "name", literal "!"
        try {
            Tokenizer varTokenizer = new Tokenizer("Hello ${name}!");
            List<Tokenizer.Token> varTokens = varTokenizer.tokenize();

            assertEquals("Variable expression should be tokenised into three parts", 3, varTokens.size());

            Tokenizer.Token first = varTokens.get(0);
            Tokenizer.Token second = varTokens.get(1);
            Tokenizer.Token third = varTokens.get(2);

            // first token – literal
            assertEquals("First token literal", "Hello ", first.getLiteral());

            // second token – variable token (key should be 'name')
            assertEquals("Variable token key", "name", second.getKey());

            // third token – literal
            assertEquals("Third token literal", "!", third.getLiteral());

        } catch (ScanException e) {
            fail("Unexpected ScanException for variable expression: " + e.getMessage());
        }
    }
}
