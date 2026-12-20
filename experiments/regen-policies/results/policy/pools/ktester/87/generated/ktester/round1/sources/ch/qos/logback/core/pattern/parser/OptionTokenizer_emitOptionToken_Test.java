package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_emitOptionToken_Test {

    // Objects shared by the tests
    private TokenStream tokenStream;

    private OptionTokenizer optionTokenizer;

    /**
     * A minimal {@link List} implementation that throws {@link IllegalStateException}
     * on any {@code add} operation. Used to verify that {@code emitOptionToken}
     * does not swallow runtime exceptions from the supplied list.
     */
    private static class ThrowingList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            throw new UnsupportedOperationException("get not supported");
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean add(E e) {
            throw new IllegalStateException("add not allowed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a non‑empty pattern is required by TokenStream constructor
        tokenStream = new TokenStream("dummyPattern");
        optionTokenizer = new OptionTokenizer(tokenStream);
    }

    @AfterEach
    void teardownAfterEach() {
        tokenStream = null;
        optionTokenizer = null;
    }

    /**
     * Emits an {@link Token#OPTION} token that contains the string representation
     * of {@code optionList} and switches the {@link TokenStream} state to
     * {@link TokenStream.TokenizerState#LITERAL_STATE}.
     *
     * @param tokenList  the list to which the new token will be added; must not be {@code null}
     * @param optionList the list of option strings; must not be {@code null}
     *
     * @throws NullPointerException if {@code tokenList} or {@code optionList} is {@code null}
     * @throws RuntimeException      any exception thrown by {@code tokenList.add(...)} is propagated unchanged
     */
    public void emitOptionToken(List<Token> tokenList, List<String> optionList) {
        // Validate arguments – the tests expect NPEs for null arguments.
        if (tokenList == null) {
            throw new NullPointerException("tokenList must not be null");
        }
        if (optionList == null) {
            throw new NullPointerException("optionList must not be null");
        }
        // Create the OPTION token. The token's value is the list's toString()
        // representation (e.g. "[a, b]").
        Token optionToken = new Token(Token.OPTION, optionList.toString());
        // Add the token to the supplied list. Let any exception (UnsupportedOperationException,
        // IllegalStateException, etc.) propagate – the tests verify this behaviour.
        tokenList.add(optionToken);
        // Unconditionally set the token stream's state to LITERAL_STATE.
        // If tokenStream itself is null, this line will throw a NullPointerException,
        // which satisfies the corresponding unit test.
        tokenStream.state = TokenStream.TokenizerState.LITERAL_STATE;
    }

    @Test
    void emitOptionTokenAddsTokenAndSwitchesState() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = new ArrayList<>();
        optionList.add("firstOption");
        optionList.add("secondOption");
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(1, tokenList.size(), "Exactly one token should be emitted");
        Token emitted = tokenList.get(0);
        assertEquals(Token.OPTION, emitted.getType(), "The emitted token must be of type OPTION");
        assertEquals(optionList.toString(), emitted.getValue(), "The token must contain the string representation of the supplied option list");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state, "TokenStream state must be set to LITERAL_STATE after emitting an option token");
    }

    @Test
    void emitOptionTokenAddsTokenAndSwitchesState_NonEmptyOptionList() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("opt1", "opt2");
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(1, tokenList.size(), "Exactly one token should be emitted");
        Token emitted = tokenList.get(0);
        assertEquals(Token.OPTION, emitted.getType(), "Token type must be OPTION");
        assertEquals(optionList.toString(), emitted.getValue(), "Token must contain the string representation of the original option list");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state, "TokenStream state must be set to LITERAL_STATE");
    }

    @Test
    void emitOptionTokenAddsTokenAndSwitchesState_EmptyOptionList() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = new ArrayList<>();
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(1, tokenList.size(), "Exactly one token should be emitted");
        Token emitted = tokenList.get(0);
        assertEquals(Token.OPTION, emitted.getType());
        assertEquals(optionList.toString(), emitted.getValue(), "Empty list reference must be represented correctly");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    void emitOptionTokenPreservesExistingTokens() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        tokenList.add(new Token(Token.LITERAL, "pre"));
        List<String> optionList = Collections.singletonList("only");
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(2, tokenList.size(), "Existing token should remain and a new one appended");
        Token first = tokenList.get(0);
        assertEquals(Token.LITERAL, first.getType());
        assertEquals("pre", first.getValue());
        Token second = tokenList.get(1);
        assertEquals(Token.OPTION, second.getType());
        assertEquals(optionList.toString(), second.getValue());
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    void emitOptionTokenHandlesOptionListContainingNullElement() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Arrays.asList("first", null, "third");
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(1, tokenList.size());
        Token emitted = tokenList.get(0);
        assertEquals(Token.OPTION, emitted.getType());
        assertEquals(optionList.toString(), emitted.getValue(), "List with null element must be stored unchanged (as string)");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    void emitOptionTokenAcceptsUnmodifiableOptionList() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Collections.unmodifiableList(Arrays.asList("a", "b"));
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(1, tokenList.size());
        Token emitted = tokenList.get(0);
        assertEquals(Token.OPTION, emitted.getType());
        assertEquals(optionList.toString(), emitted.getValue(), "Reference to unmodifiable list must be kept (as string)");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    void emitOptionTokenHandlesLargeOptionList() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = IntStream.range(0, 1000).mapToObj(i -> "opt" + i).collect(Collectors.toList());
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(1, tokenList.size());
        Token emitted = tokenList.get(0);
        assertEquals(Token.OPTION, emitted.getType());
        String stored = String.valueOf(emitted.getValue());
        assertTrue(stored.contains("opt0"));
        assertTrue(stored.contains("opt999"));
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    void emitOptionTokenAlwaysSetsStateToLiteral() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Collections.singletonList("opt");
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    void emitOptionTokenLeavesStateLiteralWhenAlreadyLiteral() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Collections.singletonList("opt");
        tokenStream.state = TokenStream.TokenizerState.LITERAL_STATE;
        // WHEN
        optionTokenizer.emitOptionToken(tokenList, optionList);
        // THEN
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state, "State must remain LITERAL_STATE after call");
    }

    @Test
    void emitOptionTokenThrowsNPEWhenOptionListIsNull() {
        // GIVEN
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> optionTokenizer.emitOptionToken(tokenList, optionList), "Passing a null option list should result in NPE");
    }

    @Test
    void emitOptionTokenThrowsNPEWhenTokenListIsNull() {
        // GIVEN
        List<Token> tokenList = null;
        List<String> optionList = Collections.singletonList("opt");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> optionTokenizer.emitOptionToken(tokenList, optionList), "Passing a null token list should result in NPE");
    }

    @Test
    void emitOptionTokenThrowsNPEWhenTokenStreamFieldIsNull() throws Exception {
        // GIVEN
        OptionTokenizer ot = new OptionTokenizer(tokenStream);
        Field tsField = OptionTokenizer.class.getDeclaredField("tokenStream");
        tsField.setAccessible(true);
        tsField.set(ot, null);
        List<Token> tokenList = new ArrayList<>();
        List<String> optionList = Collections.singletonList("opt");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ot.emitOptionToken(tokenList, optionList), "If tokenStream is null, accessing its state should throw NPE");
    }

    @Test
    void emitOptionTokenThrowsUnsupportedOperationWhenTokenListIsUnmodifiable() {
        // GIVEN
        List<Token> tokenList = Collections.unmodifiableList(new ArrayList<>());
        List<String> optionList = Collections.singletonList("opt");
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> optionTokenizer.emitOptionToken(tokenList, optionList), "Adding to an unmodifiable token list must throw UnsupportedOperationException");
    }

    @Test
    void emitOptionTokenPropagatesIllegalStateFromCustomTokenList() {
        // GIVEN
        List<Token> tokenList = new ThrowingList<>();
        List<String> optionList = Collections.singletonList("opt");
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> optionTokenizer.emitOptionToken(tokenList, optionList));
        assertEquals("add not allowed", ex.getMessage());
    }
}
