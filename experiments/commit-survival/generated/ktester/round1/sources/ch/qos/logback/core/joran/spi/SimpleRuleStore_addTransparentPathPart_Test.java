package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addTransparentPathPart_Test {

    private SimpleRuleStore ruleStore;

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore needs a Context; ContextBase is a concrete implementation.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        ruleStore = null;
    }

    private static Stream<Arguments> validSpecialCharacterProvider() {
        return Stream.of(// backslash is allowed
        Arguments.of("folder\\sub", "folder\\sub"), // asterisk is allowed
        Arguments.of("*", "*"), // non‑ASCII Unicode characters
        Arguments.of("配置", "配置"), // internal spaces must be preserved after trimming
        Arguments.of("  a b  ", "a b"), // newline and tab are trimmed away by String.trim()
        Arguments.of("\npart\t", "part"));
    }

    private static Stream<Arguments> whitespaceTrimmingProvider() {
        return Stream.of(Arguments.of("\t\n  spaced  \n\t", "spaced"), // this will trigger exception, handled below
        Arguments.of("\t\n\r", null));
    }

    @Test
    void shouldAddValidTransparentPathPart() {
        // given
        String part = "myPart";
        // when
        ruleStore.addTransparentPathPart(part);
        // then
        // package‑private access
        List<String> storedParts = ruleStore.transparentPathParts;
        assertEquals(1, storedParts.size(), "Exactly one part should be stored");
        assertEquals(part, storedParts.get(0), "Stored part should match the supplied value");
    }

    @Test
    void shouldTrimAndStorePathPart() {
        // given
        String partWithSpaces = "  spaced  ";
        // when
        ruleStore.addTransparentPathPart(partWithSpaces);
        // then
        List<String> storedParts = ruleStore.transparentPathParts;
        assertEquals(1, storedParts.size());
        assertEquals("spaced", storedParts.get(0), "Whitespace should be trimmed before storing");
    }

    @Test
    void shouldAllowMultipleTransparentPathPartsInInsertionOrder() {
        // given
        String[] parts = { "first", "second", "third" };
        // when
        for (String p : parts) {
            ruleStore.addTransparentPathPart(p);
        }
        // then
        List<String> storedParts = ruleStore.transparentPathParts;
        assertEquals(parts.length, storedParts.size());
        for (int i = 0; i < parts.length; i++) {
            assertEquals(parts[i], storedParts.get(i), "Order of insertion must be preserved");
        }
    }

    @Test
    void shouldRejectNullPathPart() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart(null));
        assertEquals("pathPart cannot be null", e.getMessage());
    }

    @Test
    void shouldRejectEmptyPathPart() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart(""));
        assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage());
    }

    @Test
    void shouldRejectWhitespaceOnlyPathPart() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart("   "));
        assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage());
    }

    @Test
    void shouldRejectPathPartContainingSlash() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart("invalid/part"));
        assertEquals("pathPart cannot contain '/', i.e. the forward slash character", e.getMessage());
    }

    /**
     * Valid inputs that contain special characters, Unicode, internal spaces,
     * or whitespace control characters. The method should trim leading/trailing
     * whitespace but otherwise store the value unchanged.
     */
    @ParameterizedTest(name = "[{index}] addTransparentPathPart(''{0}'' ) → stored ''{1}''")
    @MethodSource("validSpecialCharacterProvider")
    void shouldStoreSpecialCharacters(String input, String expectedStored) {
        // when
        ruleStore.addTransparentPathPart(input);
        // then
        List<String> stored = ruleStore.transparentPathParts;
        assertEquals(1, stored.size(), "Exactly one element should be stored");
        assertEquals(expectedStored, stored.get(0), "Stored value should match the expected trimmed result");
    }

    /**
     * Duplicate insertion should be allowed and the order of all insertions
     * (including duplicates) must be preserved.
     */
    @Test
    void shouldAllowDuplicateTransparentPathPartsPreservingOrder() {
        // given
        String[] parts = { "first", "second", "first" };
        // when
        for (String p : parts) {
            ruleStore.addTransparentPathPart(p);
        }
        // then
        List<String> stored = ruleStore.transparentPathParts;
        assertEquals(parts.length, stored.size(), "All parts, including duplicates, must be stored");
        for (int i = 0; i < parts.length; i++) {
            assertEquals(parts[i], stored.get(i), "Insertion order (including duplicates) must be preserved");
        }
    }

    /**
     * Very long input (several kilobytes) must be stored without truncation
     * or error. This also exercises the internal list handling for large strings.
     */
    @Test
    void shouldHandleExtremelyLongPathPart() {
        // given: a string of 10,000 'x' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        String veryLong = sb.toString();
        // when
        ruleStore.addTransparentPathPart(veryLong);
        // then
        List<String> stored = ruleStore.transparentPathParts;
        assertEquals(1, stored.size(), "Exactly one element should be stored");
        assertEquals(veryLong, stored.get(0), "The very long string must be stored unchanged");
    }

    /**
     * Whitespace handling: tabs, newlines and spaces surrounding the core word
     * must be trimmed.
     */
    @ParameterizedTest(name = "[{index}] whitespace trimmed from ''{0}'' → ''{1}''")
    @MethodSource("whitespaceTrimmingProvider")
    void shouldTrimVariousWhitespace(String input, String expected) {
        // when
        ruleStore.addTransparentPathPart(input);
        // then
        List<String> stored = ruleStore.transparentPathParts;
        assertEquals(1, stored.size());
        assertEquals(expected, stored.get(0));
    }

    /**
     * The second argument set in {@link #whitespaceTrimmingProvider()} is intended
     * to cause an exception because after trimming only whitespace remains.
     */
    @Test
    void shouldRejectStringContainingOnlyControlWhitespace() {
        // given
        String onlyControl = "\t\n\r";
        // when / then
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ruleStore.addTransparentPathPart(onlyControl));
        assertEquals("pathPart cannot be empty or to consist of only spaces", e.getMessage(), "Control‑whitespace‑only strings must be rejected");
    }
}