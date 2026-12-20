package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_getPrefix_Test {

    private TestListener listener;

    @Mock
    private PrintStream // Mockito mock – no real output is produced
    mockPrintStream;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use System.out as a harmless PrintStream – the tests never write to it.
        listener = new TestListener(System.out);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC; not strictly required.
        listener = null;
    }

    /**
     * Supplies the test data extracted from the JSON matrix.
     *
     * @return a stream of arguments for {@link #testGetPrefix}
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideGetPrefixCases() {
        String longString = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        return Stream.of(// 1. Default state – no prefix ever set.
        arguments(// initialPrefix
        null, // resetToNull
        false, // triggerLifecycle
        false, // expected
        null, "When the listener is created and no prefix is set (default state), getPrefix() should return null."), // 2. Simple non‑null prefix.
        arguments("TestPrefix", false, false, "TestPrefix", "After calling setPrefix(\"TestPrefix\"), getPrefix() must return the exact string that was set."), // 3. Empty string prefix.
        arguments("", false, false, "", "Setting the prefix to an empty string should be reflected by getPrefix(), returning an empty string."), // 4. Whitespace‑only prefix.
        arguments("   ", false, false, "   ", "Whitespace‑only prefixes are valid values; getPrefix() should return the whitespace string unchanged."), // 5. Very long prefix (100+ characters).
        arguments(longString, false, false, longString, "A very long prefix (100+ characters) should be stored and returned without truncation."), // 6. Reset to null after a non‑null prefix.
        arguments("Initial", // resetToNull
        true, false, null, "After setting a non‑null prefix and then explicitly resetting it to null via setPrefix(null), getPrefix() must return null."), // 7. Lifecycle start/stop must not alter the prefix.
        arguments("BeforeStart", false, // triggerLifecycle
        true, "BeforeStart", "Calling start() and stop() does not modify the prefix; getPrefix() should still return the value set before lifecycle changes."));
    }

    @Test
    @DisplayName("getPrefix() returns null when no prefix has been set")
    void getPrefix_returnsNullWhenNotSet() {
        // Given – a fresh listener (setUp already created it)
        // When
        String result = listener.getPrefix();
        // Then
        assertNull(result, "Prefix should be null before any call to setPrefix()");
    }

    @Test
    @DisplayName("getPrefix() returns the value previously set via setPrefix()")
    void getPrefix_returnsValueAfterSet() {
        // Given
        String expected = "my-prefix";
        listener.setPrefix(expected);
        // When
        String actual = listener.getPrefix();
        // Then
        assertEquals(expected, actual, "Prefix returned by getPrefix() should match the value set by setPrefix()");
    }

    /**
     * Parameterised test that iterates over all JSON‑defined cases.
     *
     * @param initialPrefix   value passed to {@code setPrefix()} before any other action
     * @param resetToNull     when {@code true} a second call {@code setPrefix(null)} is performed
     * @param triggerLifecycle when {@code true} the listener is started and then stopped
     * @param expected        the value that {@code getPrefix()} must return at the end
     * @param description     human‑readable description used as the assertion message
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideGetPrefixCases")
    void testGetPrefix(String initialPrefix, boolean resetToNull, boolean triggerLifecycle, String expected, String description) {
        // ------------------------------------------------------------
        // 1️⃣  Apply the initial prefix if one is supplied.
        // ------------------------------------------------------------
        if (initialPrefix != null) {
            listener.setPrefix(initialPrefix);
        }
        // ------------------------------------------------------------
        // 2️⃣  Optionally reset the prefix to null.
        // ------------------------------------------------------------
        if (resetToNull) {
            listener.setPrefix(null);
        }
        // ------------------------------------------------------------
        // 3️⃣  Optionally trigger the LifeCycle methods.
        // ------------------------------------------------------------
        if (triggerLifecycle) {
            listener.start();
            listener.stop();
        }
        // ------------------------------------------------------------
        // 4️⃣  Verify the observed prefix matches the expectation.
        // ------------------------------------------------------------
        assertEquals(expected, listener.getPrefix(), () -> "Failed scenario: " + description);
    }
}
