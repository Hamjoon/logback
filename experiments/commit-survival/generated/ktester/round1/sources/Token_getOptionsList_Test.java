package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Token_getOptionsList_Test {

    // Shared test data
    private static List<String> sharedOptions;

    // Instance under test
    private Token tokenWithOptions;

    private Token tokenWithoutOptions;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a reusable immutable list that will be shared across tests.
        sharedOptions = Collections.unmodifiableList(Arrays.asList("opt1", "opt2", "opt3"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a Token that carries an options list.
        tokenWithOptions = new Token(Token.OPTION, null, new ArrayList<>(sharedOptions));
        // Create a Token that does NOT carry any options (null list).
        tokenWithoutOptions = new Token(Token.SIMPLE_KEYWORD, "someValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up, but nullify references to help GC.
        tokenWithOptions = null;
        tokenWithoutOptions = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear static data.
        sharedOptions = null;
    }

    private static Stream<Arguments> basicOptionsProvider() {
        return Stream.of(Arguments.of(new Token(Token.OPTION, null, new ArrayList<>(Arrays.asList("a", "b"))), false, "non‑empty mutable list"), Arguments.of(new Token(Token.OPTION, null, new ArrayList<>()), false, "empty mutable list"), Arguments.of(new Token(Token.SIMPLE_KEYWORD, "value"), true, "null options list"));
    }

    @Test
    @DisplayName("getOptionsList() returns the exact list supplied at construction")
    void testGetOptionsListReturnsSuppliedList() {
        // Given the token was constructed with a mutable copy of sharedOptions
        List<String> options = tokenWithOptions.getOptionsList();
        // Then the returned list should be equal (by content) to the original list
        assertNotNull(options, "Options list should not be null");
        assertEquals(sharedOptions, options, "Returned options list should match the supplied list");
        // And modifications to the returned list should affect the token's internal state
        // because the constructor stores the reference directly.
        options.add("newOption");
        assertTrue(tokenWithOptions.getOptionsList().contains("newOption"), "Modifying the returned list should reflect in the token's internal list");
    }

    @Test
    @DisplayName("getOptionsList() returns null when token was created without an options list")
    void testGetOptionsListWhenNull() {
        // Given a token constructed without an options list
        // When we call getOptionsList()
        List<String> options = tokenWithoutOptions.getOptionsList();
        // Then the result should be null
        assertNull(options, "Options list should be null for tokens without options");
    }

    @Test
    @DisplayName("Empty mutable list is returned unchanged")
    void testGetOptionsListReturnsEmptyMutableList() {
        Token emptyListToken = new Token(Token.OPTION, null, new ArrayList<>());
        List<String> options = emptyListToken.getOptionsList();
        assertNotNull(options, "Options list should not be null");
        assertTrue(options.isEmpty(), "Returned list should be empty");
        assertEquals(0, options.size(), "Size must be zero");
    }

    @Test
    @DisplayName("Getter exposes mutable list – adding an element changes the size")
    void testGetOptionsListMutableAddChangesSize() {
        List<String> mutable = new ArrayList<>(Collections.singletonList("a"));
        Token token = new Token(Token.OPTION, null, mutable);
        // Add via the returned reference
        token.getOptionsList().add("b");
        // Verify the internal list reflects the change
        List<String> after = token.getOptionsList();
        assertEquals(2, after.size(), "Size should be 2 after adding an element");
        assertIterableEquals(Arrays.asList("a", "b"), after, "Elements must be in insertion order");
    }

    @Test
    @DisplayName("Unmodifiable list is returned unchanged and throws on mutation")
    void testGetOptionsListUnmodifiableListBehaviour() {
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("optA", "optB"));
        Token token = new Token(Token.OPTION, null, unmodifiable);
        List<String> returned = token.getOptionsList();
        assertSame(unmodifiable, returned, "The same unmodifiable instance must be returned");
        // Any mutating operation must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> returned.add("new"), "Adding to an unmodifiable list should throw");
        assertThrows(UnsupportedOperationException.class, () -> returned.remove(0), "Removing from an unmodifiable list should throw");
    }

    @Test
    @DisplayName("List containing null elements is returned unchanged")
    void testGetOptionsListContainsNullElement() {
        List<String> withNull = Arrays.asList("first", null, "third");
        Token token = new Token(Token.OPTION, null, withNull);
        List<String> returned = token.getOptionsList();
        assertSame(withNull, returned, "The same list instance must be returned");
        assertEquals(3, returned.size(), "List size must be 3");
        assertNull(returned.get(1), "Element at index 1 must be null");
    }

    @Test
    @DisplayName("Custom List implementation is returned unchanged and mutable")
    void testGetOptionsListCustomListImplementation() {
        // Anonymous AbstractList that delegates to an internal ArrayList
        List<String> customList = new AbstractList<String>() {

            private final List<String> backing = new ArrayList<>(Collections.singletonList("x"));

            @Override
            public String get(int index) {
                return backing.get(index);
            }

            @Override
            public int size() {
                return backing.size();
            }

            @Override
            public String set(int index, String element) {
                return backing.set(index, element);
            }
        };
        Token token = new Token(Token.OPTION, null, customList);
        List<String> returned = token.getOptionsList();
        // Verify the same instance is returned
        assertSame(customList, returned, "Custom list instance must be returned");
        // Mutate via the returned reference and ensure the backing list changes
        returned.set(0, "y");
        assertEquals("y", customList.get(0), "Mutation must affect the underlying list");
    }

    @Test
    @DisplayName("Large list (10,000 elements) is returned unchanged")
    void testGetOptionsListLargeListHandling() {
        List<String> largeList = IntStream.range(0, 10_000).mapToObj(i -> "opt" + i).collect(Collectors.toList());
        Token token = new Token(Token.OPTION, null, largeList);
        List<String> returned = token.getOptionsList();
        assertSame(largeList, returned, "The same large list instance must be returned");
        assertEquals(10_000, returned.size(), "Size must be 10,000");
        // Spot‑check first, middle and last elements
        assertEquals("opt0", returned.get(0));
        assertEquals("opt5000", returned.get(5_000));
        assertEquals("opt9999", returned.get(9_999));
    }

    @Test
    @DisplayName("List with duplicate values preserves order and duplicates")
    void testGetOptionsListDuplicateValuesPreserved() {
        List<String> dupList = Arrays.asList("dup", "dup", "unique");
        Token token = new Token(Token.OPTION, null, dupList);
        List<String> returned = token.getOptionsList();
        assertSame(dupList, returned, "The same list instance must be returned");
        assertEquals(3, returned.size(), "Size must be 3");
        assertEquals("dup", returned.get(0));
        assertEquals("dup", returned.get(1));
        assertEquals("unique", returned.get(2));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicOptionsProvider")
    @DisplayName("Parameterized basic getter behaviour")
    void testParameterizedBasicGetter(Token token, boolean expectNull, String description) {
        List<String> options = token.getOptionsList();
        if (expectNull) {
            assertNull(options, "Expected null options list for: " + description);
        } else {
            assertNotNull(options, "Expected non‑null options list for: " + description);
        }
    }
}