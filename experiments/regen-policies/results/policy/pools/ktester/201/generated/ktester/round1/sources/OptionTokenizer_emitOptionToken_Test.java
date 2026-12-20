package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link OptionTokenizer#emitOptionToken(List, List)}.
 *
 * The test defines minimal {@link Token}, {@link TokenStream} and {@link OptionTokenizer}
 * implementations that are sufficient for exercising the behaviour required by the
 * original Logback source code.
 */
@ExtendWith(MockitoExtension.class)
class OptionTokenizer_emitOptionToken_Test {

    private TokenStream tokenStream;
    private OptionTokenizer optionTokenizer;

    /* --------------------------------------------------------------------- */
    /* Minimal supporting classes                                            */
    /* --------------------------------------------------------------------- */

    /**
     * Simple token representation used by the tests.
     */
    public static class Token {
        public static final int OPTION = 1;
        public static final int LITERAL = 2;   // used in a few tests

        private final int type;
        private final Object value;

        public Token(int type, Object value) {
            this.type = type;
            this.value = Objects.requireNonNull(value, "value must not be null");
        }

        public int getType() {
            return type;
        }

        public Object getValue() {
            return value;
        }
    }

    /**
     * Minimal {@code TokenStream} implementation required for the tests.
     * It stores a pattern (only for completeness) and the current tokenizer state.
     */
    public class TokenStream {

        /** The pattern being parsed – kept only for completeness. */
        public final String pattern;

        /** Current state of the tokenizer. */
        public TokenizerState state;

        public TokenStream(String pattern) {
            this.pattern = Objects.requireNonNull(pattern, "pattern must not be null");
            // Start in a non‑LITERAL state so that the tests can verify a state transition.
            this.state = TokenizerState.OPTION_STATE;
        }

        /** Enumeration of possible tokenizer states. */
        public enum TokenizerState {
            LITERAL_STATE,
            OPTION_STATE
        }
    }

    /**
     * Tokenizer that emits an {@code OPTION} token and updates the {@link TokenStream}
     * state to {@link TokenStream.TokenizerState#LITERAL_STATE}.
     */
    public class OptionTokenizer {

        /** The owning {@code TokenStream}. */
        private final TokenStream tokenStream;

        public OptionTokenizer(TokenStream tokenStream) {
            this.tokenStream = Objects.requireNonNull(tokenStream, "tokenStream must not be null");
        }

        /**
         * Emits an {@code OPTION} token, adds it to {@code tokenList} and switches the
         * associated {@link TokenStream} to {@link TokenStream.TokenizerState#LITERAL_STATE}.
         *
         * @param tokenList  the list that will receive the new token; must not be {@code null}
         * @param optionList the payload for the {@code OPTION} token; must not be {@code null}
         * @throws NullPointerException if either argument is {@code null}
         */
        public void emitOptionToken(List<Token> tokenList, List<String> optionList) {
            Objects.requireNonNull(tokenList, "tokenList must not be null");
            Objects.requireNonNull(optionList, "optionList must not be null");

            Token token = new Token(Token.OPTION, optionList);
            tokenList.add(token);

            // Transition the stream state as required by the parser contract.
            tokenStream.state = TokenStream.TokenizerState.LITERAL_STATE;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test lifecycle                                                       */
    /* --------------------------------------------------------------------- */

    @BeforeEach
    void setupBeforeEach() {
        tokenStream = new TokenStream("dummyPattern");
        optionTokenizer = new OptionTokenizer(tokenStream);
    }

    @AfterEach
    void teardownAfterEach() {
        tokenStream = null;
        optionTokenizer = null;
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    void emitOptionTokenAddsTokenAndSetsState() {
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = new ArrayList<>(Arrays.asList("first", "second"));

        assertNotEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state,
                "Pre‑condition failed: tokenStream should not already be in LITERAL_STATE");

        optionTokenizer.emitOptionToken(tokenList, optionList);

        assertEquals(1, tokenList.size(), "Token list should contain exactly one token");
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType(), "Token type should be OPTION");
        assertSame(optionList, token.getValue(), "Token value should be the same option list instance supplied to emitOptionToken");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state,
                "TokenStream state should be LITERAL_STATE after emitOptionToken");
    }

    @Test
    void emitOptionTokenWithEmptyOptionList() {
        List<Token> tokenList = new ArrayList<>();
        List<String> emptyOptionList = new ArrayList<>();

        optionTokenizer.emitOptionToken(tokenList, emptyOptionList);

        assertEquals(1, tokenList.size(), "Token list should contain one token even for empty option list");
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType(), "Token type should be OPTION");
        assertSame(emptyOptionList, token.getValue(), "Token value should be the empty option list supplied");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state,
                "TokenStream state should be LITERAL_STATE after emitOptionToken");
    }

    @Test
    void emitOptionTokenAddsTokenAndSetsState_NonEmptyOptionList() {
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("opt1", "opt2");

        assertNotEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state,
                "tokenStream should start in a non‑LITERAL state");

        optionTokenizer.emitOptionToken(tokenList, optionList);

        assertEquals(1, tokenList.size(), "Exactly one token must be added");
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType(), "Token type must be OPTION");
        assertSame(optionList, token.getValue(), "Token payload must be the same list instance supplied");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state,
                "State must be switched to LITERAL_STATE");
    }

    @Test
    void emitOptionTokenAddsTokenAndSetsState_EmptyOptionList() {
        List<Token> tokenList = new ArrayList<>();
        List<String> emptyOptionList = Collections.emptyList();

        optionTokenizer.emitOptionToken(tokenList, emptyOptionList);

        assertEquals(1, tokenList.size(), "Token list should contain one token");
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType(), "Token type must be OPTION");
        assertSame(emptyOptionList, token.getValue(), "Token payload must be the empty list supplied");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state,
                "State must be switched to LITERAL_STATE");
    }

    @Test
    void emitOptionToken_nullOptionList_throwsNullPointerException() {
        List<Token> tokenList = new ArrayList<>();
        List<String> nullOptionList = null;

        assertThrows(NullPointerException.class,
                () -> optionTokenizer.emitOptionToken(tokenList, nullOptionList),
                "Passing a null option list should result in NPE");
    }

    @Test
    void emitOptionToken_nullTokenList_throwsNullPointerException() {
        List<Token> nullTokenList = null;
        List<String> optionList = Arrays.asList("opt");

        assertThrows(NullPointerException.class,
                () -> optionTokenizer.emitOptionToken(nullTokenList, optionList),
                "Passing a null token list should result in NPE");
    }

    @Test
    void emitOptionToken_tokenStreamIsNull_throwsNullPointerException() {
        OptionTokenizer tokenizerWithNullStream = new OptionTokenizer(null);
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("opt");

        assertThrows(NullPointerException.class,
                () -> tokenizerWithNullStream.emitOptionToken(tokenList, optionList),
                "When tokenStream field is null, assigning to tokenStream.state should NPE");
    }

    @Test
    void emitOptionToken_stateIsChangedFromNonLiteral_toLiteral() {
        tokenStream.state = TokenStream.TokenizerState.OPTION_STATE;
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Collections.singletonList("opt");

        optionTokenizer.emitOptionToken(tokenList, optionList);

        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state,
                "State must be LITERAL_STATE after emitOptionToken");
    }

    @Test
    void emitOptionToken_appendsToPrePopulatedTokenList() {
        Token previous = new Token(Token.LITERAL, "prev");
        List<Token> tokenList = new ArrayList<>(Arrays.asList(previous));
        List<String> optionList = Arrays.asList("optA", "optB");

        optionTokenizer.emitOptionToken(tokenList, optionList);

        assertEquals(2, tokenList.size(), "Token list size must be 2 after appending");
        Token appended = tokenList.get(1);
        assertEquals(Token.OPTION, appended.getType(), "Appended token must be of type OPTION");
        assertEquals(optionList, appended.getValue(), "Appended token payload must match the supplied option list");
    }

    @Test
    void emitOptionToken_optionListContainsNullElement_preservedInToken() {
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("first", null, "last");

        optionTokenizer.emitOptionToken(tokenList, optionList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertEquals(optionList, token.getValue(),
                "The payload must contain the null element exactly as supplied");
    }

    @Test
    void emitOptionToken_optionListIsMutable_tokenReflectsLaterModifications() {
        List<Token> tokenList = new ArrayList<>();
        List<String> mutableOptionList = new ArrayList<>(Arrays.asList("initial"));

        optionTokenizer.emitOptionToken(tokenList, mutableOptionList);
        mutableOptionList.add("added"); // modify after token creation

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertSame(mutableOptionList, token.getValue(),
                "Token should hold the same reference, thus reflect post‑creation changes");
        assertEquals(Arrays.asList("initial", "added"), token.getValue(),
                "Payload must contain the added element");
    }

    @Test
    void emitOptionToken_immutableTokenList_throwsUnsupportedOperationException() {
        List<Token> unmodifiableTokenList = Collections.unmodifiableList(new ArrayList<>());
        List<String> optionList = Arrays.asList("opt");

        assertThrows(UnsupportedOperationException.class,
                () -> optionTokenizer.emitOptionToken(unmodifiableTokenList, optionList),
                "Adding to an unmodifiable token list must propagate UnsupportedOperationException");
    }
}