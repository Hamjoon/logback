package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionTokenizer_emitOptionToken_Test {

    private OptionTokenizer optionTokenizer;

    private TokenStream tokenStream;

    private List<Token> tokenList;

    private List<String> optionList;

    /**
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.Arrays;
     * import java.util.List;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.ArrayList;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.stream.Collectors;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import java.lang.reflect.Field;
     *  Token type constants – only the ones needed by the tests are defined.
     */
    public static final int LITERAL = 0;

    public static final int OPTION = 2;

    /**
     * The type of this token.
     */
//     private final int type;

    /**
     * The literal value of the token (used only for LITERAL tokens).
     */
    private String value;

    @BeforeEach
    void setupBeforeEach() {
        // TokenStream needs a non‑empty pattern; the actual pattern content is irrelevant for emitOptionToken.
        tokenStream = new TokenStream("dummy-pattern");
        tokenList = new ArrayList<>();
        optionList = new ArrayList<>();
        optionList.add("firstOption");
        optionList.add("secondOption");
        optionTokenizer = new OptionTokenizer(tokenStream);
        // Initialise the TokenStream state to a non‑LITERAL_STATE value (null works because the field is package‑private).
        tokenStream.state = null;
    }

    static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(Arguments.of(new ArrayList<>(), List.of("opt1", "opt2"), 1, List.of("opt1", "opt2")), Arguments.of(new ArrayList<>(List.of(new Token(Token.LITERAL, "x"))), List.of("singleOption"), 2, List.of("singleOption")));
    }

    /**
     * Helper that extracts the (package‑private) {@code value} field from a {@link Token}.
     */
    private static String getLiteralViaReflection(Token token) {
        try {
            Field f = Token.class.getDeclaredField("value");
            f.setAccessible(true);
            return (String) f.get(token);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the token type.
     */
    public int getType() {
        return type;
    }

    /**
     * Returns the literal value (may be {@code null}).
     */
    public String getValue() {
        return value;
    }

    @Test
    void emitOptionTokenAddsTokenAndSetsState() {
        optionTokenizer.emitOptionToken(tokenList, optionList);
        assertEquals(1, tokenList.size(), "Exactly one token should be added");
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType(), "The token type should be Token.OPTION");
        assertSame(optionList, getOptionListViaReflection(token), "The token should contain the exact option list supplied to emitOptionToken");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state, "TokenStream.state must be set to LITERAL_STATE after emitOptionToken");
    }

    @Test
    void emitOptionTokenCanBeCalledMultipleTimes() {
        List<String> firstOptions = new ArrayList<>();
        firstOptions.add("first");
        optionTokenizer.emitOptionToken(tokenList, firstOptions);
        List<String> secondOptions = new ArrayList<>();
        secondOptions.add("second");
        optionTokenizer.emitOptionToken(tokenList, secondOptions);
        assertEquals(2, tokenList.size(), "Two tokens should be present after two invocations");
        Token firstToken = tokenList.get(0);
        Token secondToken = tokenList.get(1);
        assertEquals(Token.OPTION, firstToken.getType());
        assertEquals(Token.OPTION, secondToken.getType());
        assertSame(firstOptions, getOptionListViaReflection(firstToken));
        assertSame(secondOptions, getOptionListViaReflection(secondToken));
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    @DisplayName("Emits an OPTION token even when the option list is empty")
    void emitOptionTokenWithEmptyOptionList() {
        optionList = new ArrayList<>();
        optionTokenizer.emitOptionToken(tokenList, optionList);
        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());
        assertTrue(getOptionListViaReflection(token).isEmpty(), "Option list inside token should be empty");
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    @DisplayName("Appends to an existing token list without disturbing prior tokens")
    void emitOptionTokenAppendsToExistingTokens() {
        tokenList.add(new Token(Token.LITERAL, "preExisting"));
        List<String> newOpts = List.of("newOpt");
        optionTokenizer.emitOptionToken(tokenList, new ArrayList<>(newOpts));
        assertEquals(2, tokenList.size(), "Token list size should increase to 2");
        Token first = tokenList.get(0);
        Token second = tokenList.get(1);
        assertEquals(Token.LITERAL, first.getType(), "First token must stay unchanged");
        assertEquals("preExisting", getLiteralViaReflection(first));
        assertEquals(Token.OPTION, second.getType(), "Second token must be the newly added OPTION");
        assertEquals(newOpts, getOptionListViaReflection(second));
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    @Test
    @DisplayName("Throws NPE when tokenList argument is null")
    void emitOptionTokenNullTokenListThrowsNPE() {
        optionList = List.of("opt");
        assertThrows(NullPointerException.class, () -> optionTokenizer.emitOptionToken(null, optionList), "Expected NPE because tokenList is null");
    }

    @Test
    @DisplayName("Throws NPE when optionList argument is null")
    void emitOptionTokenNullOptionListThrowsNPE() {
        tokenList = new ArrayList<>();
        assertThrows(NullPointerException.class, () -> optionTokenizer.emitOptionToken(tokenList, null), "Expected NPE because optionList is null");
    }

    @Test
    @DisplayName("Throws NPE when internal tokenStream is null")
    void emitOptionTokenNullInternalTokenStreamThrowsNPE() throws Exception {
        Field tsField = OptionTokenizer.class.getDeclaredField("tokenStream");
        tsField.setAccessible(true);
        tsField.set(optionTokenizer, null);
        assertThrows(NullPointerException.class, () -> optionTokenizer.emitOptionToken(tokenList, optionList), "Expected NPE because internal tokenStream is null");
    }

    @Test
    @DisplayName("Preserves duplicate option values")
    void emitOptionTokenPreservesDuplicates() {
        optionList = List.of("dup", "dup", "unique");
        optionTokenizer.emitOptionToken(tokenList, new ArrayList<>(optionList));
        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(optionList, getOptionListViaReflection(token), "Duplicate values must be retained in the same order");
    }

    @Test
    @DisplayName("Handles option list containing a null element")
    void emitOptionTokenOptionListContainsNullElement() {
        optionList = new ArrayList<>(Arrays.asList("valid", null, "alsoValid"));
        optionTokenizer.emitOptionToken(tokenList, optionList);
        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(optionList, getOptionListViaReflection(token), "Option list should contain the null entry at index 1");
    }

    @Test
    @DisplayName("Accepts an empty string as a legitimate option")
    void emitOptionTokenOptionListWithEmptyString() {
        optionList = List.of("");
        optionTokenizer.emitOptionToken(tokenList, new ArrayList<>(optionList));
        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(optionList, getOptionListViaReflection(token), "Option list should contain the empty string");
    }

    @Test
    @DisplayName("Handles a very large option list (1000 entries)")
    void emitOptionTokenLargeOptionList() {
        optionList = IntStream.range(0, 1000).mapToObj(i -> "opt" + i).collect(Collectors.toList());
        optionTokenizer.emitOptionToken(tokenList, new ArrayList<>(optionList));
        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(optionList, getOptionListViaReflection(token), "All 1000 options must be stored without truncation");
    }

    @Test
    @DisplayName("Appends after multiple pre‑existing tokens")
    void emitOptionTokenMultiplePreExistingTokens() {
        tokenList = new ArrayList<>(Arrays.asList(new Token(Token.LITERAL, "a"), new Token(Token.LITERAL, "b")));
        List<String> newOpts = List.of("newOpt");
        optionTokenizer.emitOptionToken(tokenList, new ArrayList<>(newOpts));
        assertEquals(3, tokenList.size(), "Token list should grow to three entries");
        Token last = tokenList.get(2);
        assertEquals(Token.OPTION, last.getType(), "Last token must be OPTION");
        assertEquals(newOpts, getOptionListViaReflection(last));
    }

    @Test
    @DisplayName("State changes from EXPECTING_STATE to LITERAL_STATE")
    void emitOptionTokenStateTransitionFromExpecting() {
        tokenStream.state = null;
        optionTokenizer.emitOptionToken(tokenList, List.of("opt"));
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state, "State must transition to LITERAL_STATE");
    }

    @Test
    @DisplayName("State remains LITERAL_STATE if already set")
    void emitOptionTokenStateAlreadyLiteral() {
        tokenStream.state = TokenStream.TokenizerState.LITERAL_STATE;
        optionTokenizer.emitOptionToken(tokenList, List.of("opt"));
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state, "State should stay LITERAL_STATE");
    }

    @ParameterizedTest(name = "[{index}] tokenList size={0.size()}, optionList={1}")
    @MethodSource("basicScenariosProvider")
    @DisplayName("Parameterized basic scenarios")
    void emitOptionTokenParameterizedBasic(List<Token> preList, List<String> opts, int expectedSize, List<String> expectedOptionList) {
        tokenList = preList;
        optionTokenizer.emitOptionToken(tokenList, new ArrayList<>(opts));
        assertEquals(expectedSize, tokenList.size());
        Token added = tokenList.get(tokenList.size() - 1);
        assertEquals(Token.OPTION, added.getType());
        assertEquals(expectedOptionList, getOptionListViaReflection(added));
        assertEquals(TokenStream.TokenizerState.LITERAL_STATE, tokenStream.state);
    }

    /**
     * Helper that extracts the (package‑private) {@code optionList} field from a {@link Token}.
     */
    @SuppressWarnings("unchecked")
    private static List<String> getOptionListViaReflection(Token token) {
        try {
            Field f = Token.class.getDeclaredField("optionList");
            f.setAccessible(true);
            return (List<String>) f.get(token);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}