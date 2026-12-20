package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizer_emitOptionToken_2_STest {

    @Test
    public void testEmitOptionToken() throws ScanException {
        // -----------------------------------------------------------------
        // 1. Normal case – a non‑empty option list should produce an OPTION token
        // -----------------------------------------------------------------
        // TokenStream is required to construct an OptionTokenizer.
        // An empty pattern is sufficient for this test because we never invoke
        // the actual parsing logic – we only call emitOptionToken().
        TokenStream tokenStream = new TokenStream("");
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream);

        List<TokenStream.Token> tokenList = new ArrayList<>();
        List<String> optionList = new ArrayList<>();
        optionList.add("myOption");

        // invoke the method under test
        tokenizer.emitOptionToken(tokenList, optionList);

        // verify that exactly one token was emitted
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        TokenStream.Token token = tokenList.get(0);
        // the token type must be OPTION (as defined in TokenStream.TokenType)
        assertEquals("Token type must be OPTION",
                TokenStream.TokenType.OPTION, token.type);
        // the token value must be the option string we supplied
        assertEquals("Token value must match the option string",
                "myOption", token.value);

        // -----------------------------------------------------------------
        // 2. Edge case – an empty option list must not emit any token
        // -----------------------------------------------------------------
        List<TokenStream.Token> emptyTokenList = new ArrayList<>();
        List<String> emptyOptionList = new ArrayList<>();

        tokenizer.emitOptionToken(emptyTokenList, emptyOptionList);

        // no token should be added when the option list is empty
        assertTrue("No token should be emitted for an empty option list",
                emptyTokenList.isEmpty());
    }
}
