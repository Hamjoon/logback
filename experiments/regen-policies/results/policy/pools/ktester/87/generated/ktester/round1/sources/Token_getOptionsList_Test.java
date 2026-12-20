package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class Token_getOptionsList_Test {

    /**
     * Token instance that holds a non‑null options list.
     */
    private Token tokenWithOptions;

    /**
     * Token instance that holds a null options list.
     */
    private Token tokenWithoutOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Normal construction – a mutable list is passed to the Token.
        List<String> options = new ArrayList<>(Arrays.asList("opt1", "opt2", "opt3"));
        tokenWithOptions = new Token(Token.OPTION, null, options);
        // optionsList will be null
        tokenWithoutOptions = new Token(Token.OPTION);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent.
        tokenWithOptions = null;
        tokenWithoutOptions = null;
    }

    /**
     * Uses reflection to set the private final {@code optionsList} field of a {@link Token}
     * instance. This is required for test scenarios where the public API does not expose
     * a suitable constructor.
     *
     * @param token the Token whose field should be modified
     * @param list  the list to inject (may be mutable, immutable, empty or contain nulls)
     * @throws Exception if reflection fails
     */
    private static void setOptionsListViaReflection(Token token, List<String> list) throws Exception {
        Field field = Token.class.getDeclaredField("optionsList");
        field.setAccessible(true);
        // Directly set the field; the final modifier is ignored for test purposes.
        field.set(token, list);
    }

    @Test
    @DisplayName("getOptionsList() returns the exact list supplied to the constructor")
    void testGetOptionsListReturnsProvidedList() {
        // given – tokenWithOptions is already created in @BeforeEach
        // when
        List<String> returned = tokenWithOptions.getOptionsList();
        // then
        assertNotNull(returned, "The options list should not be null");
        assertEquals(3, returned.size(), "The options list should contain three elements");
        assertEquals("opt1", returned.get(0));
        assertEquals("opt2", returned.get(1));
        assertEquals("opt3", returned.get(2));
        // The returned list should be the same instance that was passed to the constructor
        // (Token does not copy the list, it stores the reference).
        assertSame(tokenWithOptions.getOptionsList(), returned, "The returned list should be the same instance stored inside the Token");
    }

    @Test
    @DisplayName("getOptionsList() returns null when no options were supplied")
    void testGetOptionsListWhenNull() {
        // given – tokenWithoutOptions is already created in @BeforeEach
        // when
        List<String> returned = tokenWithoutOptions.getOptionsList();
        // then
        assertNull(returned, "When a Token is constructed without an options list, getOptionsList() must return null");
    }

    @Test
    @DisplayName("getOptionsList() returns an empty list when the token was constructed with one")
    void testGetOptionsListEmpty() throws Exception {
        // Create a token with an empty mutable list via reflection (no public ctor for it).
        Token emptyToken = new Token(Token.OPTION);
        setOptionsListViaReflection(emptyToken, new ArrayList<>());
        List<String> returned = emptyToken.getOptionsList();
        assertNotNull(returned, "The returned list should not be null even if it is empty");
        assertTrue(returned.isEmpty(), "The list should be empty");
    }

    @Test
    @DisplayName("Modifying the list returned by getOptionsList() mutates the token's internal state")
    void testGetOptionsListMutability() {
        List<String> returned = tokenWithOptions.getOptionsList();
        returned.add("newOpt");
        // The internal state must reflect the added element.
        List<String> after = tokenWithOptions.getOptionsList();
        assertEquals(4, after.size(), "The internal list should now contain four elements");
        assertEquals("newOpt", after.get(3), "The newly added element must be present");
    }

    @Test
    @DisplayName("Attempting to modify an immutable internal options list throws UnsupportedOperationException")
    void testGetOptionsListImmutableList() throws Exception {
        Token immutableToken = new Token(Token.OPTION);
        // Collections.emptyList() is immutable.
        setOptionsListViaReflection(immutableToken, Collections.emptyList());
        List<String> returned = immutableToken.getOptionsList();
        assertSame(Collections.emptyList(), returned, "The returned list should be the immutable instance we set");
        assertThrows(UnsupportedOperationException.class, () -> returned.add("shouldFail"), "Adding to an immutable list must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("getOptionsList() preserves null elements inside the list")
    void testGetOptionsListNullElement() throws Exception {
        List<String> listWithNull = new ArrayList<>(Arrays.asList(null, "valid"));
        Token token = new Token(Token.OPTION);
        setOptionsListViaReflection(token, listWithNull);
        List<String> returned = token.getOptionsList();
        assertEquals(2, returned.size(), "List size must be 2");
        assertNull(returned.get(0), "First element should be null");
        assertEquals("valid", returned.get(1), "Second element should be the valid string");
    }

    @Test
    @DisplayName("Calling a mutating method on a null options list results in NullPointerException")
    void testGetOptionsListModifyNullList() {
        // tokenWithoutOptions already has a null internal list.
        List<String> returned = tokenWithoutOptions.getOptionsList();
        assertNull(returned, "Returned list must be null");
        assertThrows(NullPointerException.class, () -> returned.add("any"), "Calling add on a null reference should throw NullPointerException");
    }
}
