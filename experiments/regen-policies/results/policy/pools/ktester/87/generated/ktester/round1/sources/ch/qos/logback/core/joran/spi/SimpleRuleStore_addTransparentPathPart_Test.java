package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

class SimpleRuleStore_addTransparentPathPart_Test {

    private SimpleRuleStore simpleRuleStore;

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        simpleRuleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        simpleRuleStore = null;
    }

    /**
     * Supplies all invalid inputs defined in the JSON specification.
     * Each argument consists of:
     *   - the raw input string (may be {@code null})
     *   - the expected exception message
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> invalidInputProvider() {
        return Stream.of(// null
        org.junit.jupiter.params.provider.Arguments.of(null, "pathPart cannot be null", "null input"), // empty string
        org.junit.jupiter.params.provider.Arguments.of("", "pathPart cannot be empty or to consist of only spaces", "empty string"), // spaces only
        org.junit.jupiter.params.provider.Arguments.of("   ", "pathPart cannot be empty or to consist of only spaces", "spaces only"), // contains slash
        org.junit.jupiter.params.provider.Arguments.of("foo/bar", "pathPart cannot contain '/', i.e. the forward slash character", "slash inside string"), // tab character only
        org.junit.jupiter.params.provider.Arguments.of("\t", "pathPart cannot be empty or to consist of only spaces", "tab character only"), // newline character only
        org.junit.jupiter.params.provider.Arguments.of("\n", "pathPart cannot be empty or to consist of only spaces", "newline character only"), // whitespace around slash -> after trim becomes "/"
        org.junit.jupiter.params.provider.Arguments.of("   /   ", "pathPart cannot contain '/', i.e. the forward slash character", "slash surrounded by whitespace"));
    }

    /**
     * Supplies all valid inputs defined in the JSON specification.
     * Each argument consists of:
     *   - the raw input string supplied to the method
     *   - the expected stored value after trimming (may be identical to input)
     *   - a description for readability
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> validInputProvider() {
        return Stream.of(// simple alphanumeric
        org.junit.jupiter.params.provider.Arguments.of("foo", "foo", "simple alphanumeric"), // leading/trailing whitespace should be trimmed
        org.junit.jupiter.params.provider.Arguments.of("  bar  ", "bar", "whitespace trimmed"), // hyphens and underscores allowed
        org.junit.jupiter.params.provider.Arguments.of("config-1_2", "config-1_2", "hyphens and underscores"), // Unicode characters
        org.junit.jupiter.params.provider.Arguments.of("路径", "路径", "unicode characters"), // Very long string (100+ chars)
        org.junit.jupiter.params.provider.Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "very long string"), // Duplicate entry test – we will call the method twice in the test itself
        org.junit.jupiter.params.provider.Arguments.of("dup", "dup", "duplicate entry"));
    }

    @Test
    void addTransparentPathPart_null_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> simpleRuleStore.addTransparentPathPart(null));
        assertEquals("pathPart cannot be null", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_emptyString_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> simpleRuleStore.addTransparentPathPart(""));
        assertEquals("pathPart cannot be empty or to consist of only spaces", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_spacesOnly_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> simpleRuleStore.addTransparentPathPart("   "));
        assertEquals("pathPart cannot be empty or to consist of only spaces", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_containsSlash_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> simpleRuleStore.addTransparentPathPart("foo/bar"));
        assertEquals("pathPart cannot contain '/', i.e. the forward slash character", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_validString_doesNotThrow() {
        assertDoesNotThrow(() -> simpleRuleStore.addTransparentPathPart("foo"));
        // Adding the same part again is allowed (the contract does not forbid duplicates)
        assertDoesNotThrow(() -> simpleRuleStore.addTransparentPathPart("foo"));
    }

    @Test
    void removeTransparentPathParts_usesAddedTransparentPathPart() {
        // Arrange: register a transparent part
        simpleRuleStore.addTransparentPathPart("secret");
        // Act: remove transparent parts from a path that contains the registered part
        ElementPath original = new ElementPath("secret/keep/me");
        ElementPath cleaned = simpleRuleStore.removeTransparentPathParts(original);
        // Assert: the "secret" segment should be stripped, leaving "keep/me"
        assertEquals(new ElementPath("keep/me"), cleaned, "The transparent path part should be removed from the element path");
    }

    @ParameterizedTest(name = "[{index}] Invalid input: {2}")
    @MethodSource("invalidInputProvider")
    void addTransparentPathPart_invalidInputs_throwsIllegalArgumentException(String input, String expectedMessage, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> simpleRuleStore.addTransparentPathPart(input), "Expected IllegalArgumentException for case: " + description);
        assertEquals(expectedMessage, ex.getMessage(), "Exception message mismatch for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] Valid input: {2}")
    @MethodSource("validInputProvider")
    void addTransparentPathPart_validInputs_storesCorrectly(String rawInput, String expectedStored, String description) throws Exception {
        // First call – should not throw
        assertDoesNotThrow(() -> simpleRuleStore.addTransparentPathPart(rawInput), "First insertion should not throw for case: " + description);
        // Access the private List<String> transparentPathParts via reflection
        Field listField = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> storedList = (List<String>) listField.get(simpleRuleStore);
        // Verify that the trimmed value is present as the last element
        assertFalse(storedList.isEmpty(), "transparentPathParts should contain at least one element");
        assertEquals(expectedStored, storedList.get(storedList.size() - 1), "Stored value mismatch for case: " + description);
        // Special handling for the duplicate‑entry scenario:
        if ("duplicate entry".equals(description)) {
            // Add the same part again
            assertDoesNotThrow(() -> simpleRuleStore.addTransparentPathPart(rawInput), "Second insertion (duplicate) should not throw");
            // Refresh the field value
            List<String> updatedList = (List<String>) listField.get(simpleRuleStore);
            // Expect two occurrences of the same trimmed string
            long occurrences = updatedList.stream().filter(s -> s.equals(expectedStored)).count();
            assertEquals(2L, occurrences, "Duplicate entry should result in two identical elements in the list");
        }
    }
}
