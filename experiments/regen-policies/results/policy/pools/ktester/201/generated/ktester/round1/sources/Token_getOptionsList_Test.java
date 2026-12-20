package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Token_getOptionsList_Test {

    // Tokens used in the tests
    private Token tokenWithOptions;

    private Token tokenWithoutOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a token that carries an options list
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        tokenWithOptions = new Token(Token.OPTION, "someValue", opts);
        // Prepare a token that does NOT carry an options list (null)
        tokenWithoutOptions = new Token(Token.SIMPLE_KEYWORD, "simple");
    }

    /**
     * Supplies the tokens and expected lists for the parameterized test above.
     */
    private static Stream<Arguments> provideTokensWithExpectedLists() {
        // Case 1: EOF token with an empty list
        List<String> emptyList = Collections.emptyList();
        Token eofToken = new Token(Token.EOF, "EOF", emptyList);
        // Case 2: SIMPLE_KEYWORD token with a non‑empty list
        List<String> nonEmpty = Arrays.asList("optA", "optB");
        Token simpleKeywordToken = new Token(Token.SIMPLE_KEYWORD, "KEY", nonEmpty);
        return Stream.of(Arguments.of(eofToken, emptyList, "Verify that getOptionsList() returns the empty options list that was provided when constructing the Token."), Arguments.of(simpleKeywordToken, nonEmpty, "Check that a non‑empty options list is returned unchanged and that the returned reference is the original list."));
    }

    @Test
    @DisplayName("getOptionsList() returns the exact list supplied to the constructor")
    void getOptionsList_returnsSuppliedList() {
        List<String> expected = new ArrayList<>();
        expected.add("alpha");
        expected.add("beta");
        Token token = new Token(Token.OPTION, "keyword", expected);
        // The method should return the same reference (not a copy)
        assertSame(expected, token.getOptionsList(), "The options list returned should be the same instance that was passed to the constructor");
    }

    @Test
    @DisplayName("getOptionsList() returns null when token was created without an options list")
    void getOptionsList_returnsNullWhenNoOptions() {
        assertNull(tokenWithoutOptions.getOptionsList(), "When a token is constructed without an options list the getter should return null");
    }

    @Test
    @DisplayName("Modifications to the original list are reflected in the token's options list")
    void getOptionsList_reflectsExternalModifications() {
        List<String> mutableList = new ArrayList<>();
        mutableList.add("initial");
        Token token = new Token(Token.OPTION, "kw", mutableList);
        // Modify the original list after token creation
        mutableList.add("addedLater");
        // The token should see the change because it holds the same reference
        List<String> retrieved = token.getOptionsList();
        assertEquals(2, retrieved.size(), "The token's options list should reflect modifications made to the original list");
        assertTrue(retrieved.contains("addedLater"), "The newly added element should be present in the token's options list");
    }

    /**
     * Parameterized test covering cases where a token is constructed with a
     * non‑null options list and we want to verify that the getter returns the
     * exact same instance and the expected contents.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideTokensWithExpectedLists")
    @DisplayName("getOptionsList() returns the exact list supplied (parameterized)")
    void getOptionsList_returnsExactList(Token token, List<String> expectedList, String description) {
        // Verify that the returned list is the same instance
        assertSame(expectedList, token.getOptionsList(), "The options list should be the exact instance supplied to the constructor");
        // Verify size and contents
        assertEquals(expectedList.size(), token.getOptionsList().size(), "Returned list size should match the expected size");
        assertIterableEquals(expectedList, token.getOptionsList(), "Returned list contents should match the expected contents");
    }

    /**
     * Test that mutations performed on the original list after token construction
     * are visible through {@code getOptionsList()}, confirming that no defensive
     * copy is made.
     */
    @Test
    @DisplayName("getOptionsList() reflects mutations performed on the original list after construction")
    void getOptionsList_reflectsPostConstructionMutations() {
        // Prepare a mutable list and add an initial element
        List<String> mutable = new ArrayList<>();
        mutable.add("first");
        // Create the token with the mutable list
        Token token = new Token(Token.COMPOSITE_KEYWORD, "COMP", mutable);
        // Mutate the list after the token has been created
        mutable.add("second");
        // Retrieve the options list from the token
        List<String> retrieved = token.getOptionsList();
        // The retrieved list should reflect both elements
        assertEquals(2, retrieved.size(), "The token's options list should contain both elements after external mutation");
        assertTrue(retrieved.containsAll(Arrays.asList("first", "second")), "The token's options list should contain ['first', 'second']");
        // Also verify that the same instance is returned
        assertSame(mutable, retrieved, "The options list returned should be the exact same instance supplied to the constructor");
    }
}