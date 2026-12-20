package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addTransparentPathPart_Test {

    private SimpleRuleStore ruleStore;

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore only needs a Context; ContextBase is a concrete implementation.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        ruleStore = null;
    }

    /**
     * Provides a stream of valid inputs together with an optional description.
     */
    private static Stream<Arguments> validPathPartsProvider() {
        return Stream.of(Arguments.of("foo", "simple alphanumeric"), Arguments.of("  bar  ", "leading/trailing whitespace is trimmed"), Arguments.of("!@#$%^&*()", "special characters other than '/' are allowed"), Arguments.of("éclair", "unicode characters are accepted"), Arguments.of("*", "asterisk is not prohibited"), Arguments.of(generateLongString(1000), "very long string (1000 chars)"), Arguments.of("duplicate", "duplicate entry – second addition should succeed"));
    }

    /**
     * Helper that creates a string consisting of {@code length} repetitions of 'a'.
     */
    private static String generateLongString(int length) {
        return "a".repeat(length);
    }

    @Test
    void addTransparentPathPart_nullArgument_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart(null));
        assertEquals("pathPart cannot be null", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_emptyString_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart(""));
        assertEquals("pathPart cannot be empty or to consist of only spaces", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_whitespaceOnly_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart("   "));
        assertEquals("pathPart cannot be empty or to consist of only spaces", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_containsSlash_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart("foo/bar"));
        assertEquals("pathPart cannot contain '/', i.e. the forward slash character", ex.getMessage());
    }

    @Test
    void addTransparentPathPart_validInput_addsSuccessfully() {
        // First valid addition – should not throw
        assertDoesNotThrow(() -> ruleStore.addTransparentPathPart("foo"));
        // Second valid addition – also should not throw
        assertDoesNotThrow(() -> ruleStore.addTransparentPathPart("bar"));
        // Adding a string with surrounding spaces – it will be trimmed and added
        assertDoesNotThrow(() -> ruleStore.addTransparentPathPart("  baz  "));
        // No exception means the method behaved as expected.
        // Further behavioural verification would require a public accessor,
        // which SimpleRuleStore does not expose, so we limit the test to the contract.
    }

    @ParameterizedTest(name = "addTransparentPathPart_validInput_{index}: {1}")
    @MethodSource("validPathPartsProvider")
    void addTransparentPathPart_validInputs_addsSuccessfully(String input, String description) throws Exception {
        // Act – first addition
        assertDoesNotThrow(() -> ruleStore.addTransparentPathPart(input), "First addition should not throw");
        // Verify that the trimmed value is stored (reflection used to avoid package‑private coupling)
        List<String> stored = getTransparentPathPartsViaReflection();
        assertFalse(stored.isEmpty(), "List should contain at least one element after addition");
        // The stored value must equal the trimmed version of the input
        String expected = input.trim();
        assertEquals(expected, stored.get(stored.size() - 1), "Stored value should be the trimmed input");
        // Act – second addition for the "duplicate" case to ensure duplicates are allowed
        if ("duplicate".equals(input)) {
            assertDoesNotThrow(() -> ruleStore.addTransparentPathPart(input), "Second duplicate addition should not throw");
            List<String> afterDuplicate = getTransparentPathPartsViaReflection();
            // Expect two occurrences of the same trimmed string
            long count = afterDuplicate.stream().filter(s -> s.equals(expected)).count();
            assertEquals(2L, count, "Duplicate value should appear twice in the list");
        }
    }

    /* --------------------------------------------------------------
     *  Helper to read the private (package‑private) field via reflection.
     * -------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private List<String> getTransparentPathPartsViaReflection() throws Exception {
        Field field = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        field.setAccessible(true);
        return (List<String>) field.get(ruleStore);
    }
}