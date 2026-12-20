package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class OptionTokenizer_tokenize_1_SBTest {

    @Test
    public void testTokenize() throws Exception {
        // pattern that would appear after the opening '{' of an option token
        // we omit the opening brace because the tokenizer expects the first
        // character *after* it. The closing brace must be present.
        String pattern = "option1,option2}";

        // Create a TokenStream – this is the outer class that holds the parsing state.
        TokenStream tokenStream = new TokenStream(pattern);

        // The tokenizer expects that the first character (pattern.charAt(0)) has already
        // been read and that the stream pointer points to the *next* character.
        // We therefore advance the internal pointer to 1 via reflection.
        Field pointerField = TokenStream.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(tokenStream, 1); // point to the character after the first one

        // Instantiate the inner OptionTokenizer.
        OptionTokenizer optionTokenizer = tokenStream.new OptionTokenizer();

        // Prepare a list that will receive the emitted token.
        List<TokenStream.Token> tokenList = new ArrayList<>();

        // Invoke the method under test – the first character is the 'o' of "option1".
        optionTokenizer.tokenize(pattern.charAt(0), tokenList);

        // Verify that exactly one token was emitted.
        assertEquals("Exactly one token should be emitted", 1, tokenList.size());

        // Verify that the token type is OPTION.
        TokenStream.Token token = tokenList.get(0);
        assertEquals("Token type should be OPTION",
                TokenStream.Token.Type.OPTION, token.getType());

        // The token value should be a List<String> containing the two options,
        // with whitespace trimmed (none in this case).
        @SuppressWarnings("unchecked")
        List<String> options = (List<String>) token.getValue();

        assertThat("Option list should contain exactly two entries",
                options, contains("option1", "option2"));
    }
}
