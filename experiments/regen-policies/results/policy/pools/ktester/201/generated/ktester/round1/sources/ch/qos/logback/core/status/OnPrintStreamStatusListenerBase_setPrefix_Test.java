package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.io.PrintStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_setPrefix_Test {

    @Mock
    private PrintStream // used only to satisfy the abstract method
    mockPrintStream;

    private TestListener listener;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks for this test method.
        MockitoAnnotations.openMocks(this);
        // Create a fresh listener instance for each test.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the listener reference.
        listener = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// regular non‑empty prefix
        Arguments.of("TestPrefix", "TestPrefix"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace‑only string
        Arguments.of("   ", "   "));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// newline and tab characters
        Arguments.of("\n\tPrefixWithWhitespace\n", "\n\tPrefixWithWhitespace\n"), // Unicode emoji characters
        Arguments.of("😀🚀✨UnicodePrefix", "😀🚀✨UnicodePrefix"), // Very long prefix (10,000 'a' characters)
        Arguments.of("a".repeat(10_000), "a".repeat(10_000)), // Embedded null character
        Arguments.of("PrefixWith\0NullChar", "PrefixWith\0NullChar"), // Wide range of punctuation and symbols
        Arguments.of("PrefixWithSpecial!@#$%^&*()_+[]{}|;:',.<>/?", "PrefixWithSpecial!@#$%^&*()_+[]{}|;:',.<>/?"));
    }

    private static Stream<Arguments> multipleInvocationsProvider() {
        return Stream.of(// Two successive non‑null prefixes – the second should win
        Arguments.of(List.of("First", "Second"), "Second"), // Non‑null followed by null – final value should be null
        Arguments.of(List.of("Initial", null), null), // Null followed by non‑null – final value should be the non‑null one
        Arguments.of(List.of(null, "NonNullAfterNull"), "NonNullAfterNull"));
    }

    @Test
    @DisplayName("setPrefix should store the provided prefix and be retrievable via getPrefix")
    void setPrefixStoresValue() {
        // given
        String expectedPrefix = "myPrefix";
        // when
        listener.setPrefix(expectedPrefix);
        // then
        assertEquals(expectedPrefix, listener.getPrefix(), "The prefix returned by getPrefix() should match the value set via setPrefix()");
    }

    @Test
    @DisplayName("setPrefix should allow null values")
    void setPrefixAcceptsNull() {
        // given
        String expectedPrefix = null;
        // when
        listener.setPrefix(expectedPrefix);
        // then
        assertNull(listener.getPrefix(), "The prefix should be null after setting a null value");
    }

    @Test
    @DisplayName("Initial prefix should be null before any setPrefix call")
    void initialPrefixIsNull() {
        // then
        assertNull(listener.getPrefix(), "Before any call to setPrefix(), the prefix should be null");
    }

    @ParameterizedTest(name = "[{index}] setPrefix(''{0}'') → getPrefix() = ''{1}''")
    @MethodSource("basicFunctionalityProvider")
    @DisplayName("setPrefix - basic functionality")
    void setPrefixBasicFunctionality(String input, String expected) {
        listener.setPrefix(input);
        assertEquals(expected, listener.getPrefix(), () -> "Expected prefix to be '" + expected + "' after setting '" + input + "'");
    }

    @ParameterizedTest(name = "[{index}] setPrefix(''{0}'') → getPrefix() = ''{1}''")
    @MethodSource("edgeCasesProvider")
    @DisplayName("setPrefix - edge cases")
    void setPrefixEdgeCases(String input, String expected) {
        listener.setPrefix(input);
        assertEquals(expected, listener.getPrefix(), () -> "Edge case failed for input: '" + input + "'");
    }

    @ParameterizedTest(name = "[{index}] setPrefix sequence {0} → final getPrefix() = ''{1}''")
    @MethodSource("multipleInvocationsProvider")
    @DisplayName("setPrefix - multiple invocations")
    void setPrefixMultipleInvocations(List<String> prefixes, String expected) {
        // Apply each prefix in order
        for (String p : prefixes) {
            listener.setPrefix(p);
        }
        // Verify that the last invocation determines the stored value
        assertEquals(expected, listener.getPrefix(), () -> "After invoking setPrefix with " + prefixes + " the expected prefix was '" + expected + "'");
    }
}
