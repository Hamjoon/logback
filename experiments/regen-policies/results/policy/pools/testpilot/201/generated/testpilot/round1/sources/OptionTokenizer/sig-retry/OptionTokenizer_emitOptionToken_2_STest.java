package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link OptionTokenizer#emitOptionToken(List, List)}.
 */
public class OptionTokenizer_emitOptionToken_2_STest {

    @Test
    public void testEmitOptionToken() {
        // --------------------------------------------------------------------
        // Prepare a tokenizer – it needs a TokenStream (which itself needs an
        // escape util). The default AsIsEscapeUtil works fine for the purpose of
        // this test.
        // --------------------------------------------------------------------
        IEscapeUtil escapeUtil = new AsIsEscapeUtil();
        TokenStream tokenStream = new TokenStream(escapeUtil);
        OptionTokenizer tokenizer = new OptionTokenizer(tokenStream);

        // --------------------------------------------------------------------
        // 1) Non‑empty option list – the token list should receive a single
        //    OPTION token whose value is exactly the supplied list.
        // --------------------------------------------------------------------
        List<TokenStream.Token> tokenList1 = new ArrayList<>();
        List<String> optionList1 = new ArrayList<>();
        optionList1.add("firstOption");
        optionList1.add("secondOption");

        tokenizer.emitOptionToken(tokenList1, optionList1);

        assertThat("Token list should contain exactly one token", tokenList1, Matchers.hasSize(1));
        TokenStream.Token token1 = tokenList1.get(0);
        assertEquals("Token type must be OPTION", TokenStream.Token.OPTION, token1.type);
        assertEquals("Token value must be the original option list", optionList1, token1.value);

        // --------------------------------------------------------------------
        // 2) Empty option list – the method should still emit an OPTION token
        //    whose value is an empty list (not null).
        // --------------------------------------------------------------------
        List<TokenStream.Token> tokenList2 = new ArrayList<>();
        List<String> optionList2 = new ArrayList<>(); // empty

        tokenizer.emitOptionToken(tokenList2, optionList2);

        assertThat("Token list should contain exactly one token for empty options", tokenList2, Matchers.hasSize(1));
        TokenStream.Token token2 = tokenList2.get(0);
        assertEquals("Token type must be OPTION even for empty options", TokenStream.Token.OPTION, token2.type);
        assertEquals("Token value must be the empty option list", optionList2, token2.value);
    }
}
