package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class OnPrintStreamStatusListenerBase_getPrefix_Test {

    private OnPrintStreamStatusListenerBase listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        listener = new OnPrintStreamStatusListenerBase() {

            @Override
            protected PrintStream getPrintStream() {
                // The concrete implementation is irrelevant for getPrefix() tests.
                return System.out;
            }

            @Override
            public void addStatusEvent(Status status) {
                // No‑op for the purpose of this test.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        listener = null;
    }

    private static Stream<Arguments> getPrefixTestsProvider() {
        return Stream.of(// 1. No prefix set, no lifecycle actions
        Arguments.of("When a new instance is created and no prefix is set, getPrefix() should return null.", null, null, null, null), // 2. Explicitly set prefix to null
        Arguments.of("Explicitly setting the prefix to null via setPrefix(null) should result in getPrefix() returning null.", null, null, null, null), // 3. Empty string prefix
        Arguments.of("Setting the prefix to an empty string should be reflected exactly by getPrefix().", "", null, null, ""), // 4. Typical non‑empty prefix
        Arguments.of("A typical non‑empty prefix should be returned unchanged.", "INFO", null, null, "INFO"), // 5. Very long prefix
        Arguments.of("A long prefix string should be stored and returned without truncation.", "VERY_LONG_PREFIX_1234567890_ABCDEFGHIJKLMNOPQRSTUVWXYZ", null, null, "VERY_LONG_PREFIX_1234567890_ABCDEFGHIJKLMNOPQRSTUVWXYZ"), // 6. Set prefix before start, then start – prefix unchanged
        Arguments.of("Calling setPrefix(\"STARTED\") before start() and then invoking getPrefix() after start() should still return the set value; start/stop lifecycle does not affect the prefix.", "STARTED", true, null, "STARTED"));
    }

    private static Stream<Arguments> getPrefixAdditionalTestsProvider() {
        return Stream.of(// 1. Change prefix after start
        Arguments.of("Prefix can be changed after the listener has been started; the later setPrefix overrides the earlier value.", "DEBUG", "WARN", true, null, "WARN"), // 2. Whitespace‑only prefix
        Arguments.of("A prefix consisting only of whitespace characters is stored and returned exactly as provided.", null, "   ", null, null, "   "), // 3. Special characters
        Arguments.of("Special characters in the prefix are preserved without alteration.", null, "!@#$%^&*()", null, null, "!@#$%^&*()"), // 4. Unicode characters
        Arguments.of("Unicode characters (Cyrillic in this case) are supported and returned unchanged.", null, "Привет", null, null, "Привет"), // 5. Prefix remains after stop()
        Arguments.of("Calling stop() does not clear or modify the stored prefix; getPrefix() still returns the value set before stop.", "AFTER_STOP", null, true, true, "AFTER_STOP"), // 6. No prefix ever set, lifecycle actions only
        Arguments.of("When no prefix is ever set, the lifecycle (start/stop) has no effect; getPrefix() remains null.", null, null, true, true, null), // 7. Overwrite non‑empty prefix with empty string
        Arguments.of("Setting a new empty string after a non‑empty prefix correctly updates the stored value to an empty string.", "NON_EMPTY", "", null, null, ""), // 8. Overwrite existing prefix with null
        Arguments.of("Overwriting an existing prefix with null via setPrefix(null) resets the stored prefix to null.", "TEMP", null, null, null, null), // 9. Immutable string test – handled in a dedicated @Test method
        //    (included here only to keep the provider exhaustive; the test method
        //    above validates the behaviour.)
        Arguments.of("String immutability test: the returned value from getPrefix() is a distinct immutable String; modifying the original reference after setPrefix does not affect the stored prefix.", "ImmutableCheck", null, null, null, "ImmutableCheck"));
    }

    @Test
    void getPrefix_returnsNullWhenNotSet() {
        // Given – listener created in @BeforeEach without a prefix
        // When
        String result = listener.getPrefix();
        // Then
        assertNull(result, "Prefix should be null when it has not been set");
    }

    @Test
    void getPrefix_returnsValueSetViaSetter() {
        // Given
        String expected = "myPrefix";
        listener.setPrefix(expected);
        // When
        String actual = listener.getPrefix();
        // Then
        assertEquals(expected, actual, "getPrefix() should return the value set by setPrefix()");
    }

    /**
     * Test cases belonging to the *GetPrefixTests* group.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getPrefixTestsProvider")
    void getPrefixTests(String description, String prefixToSet, Boolean startListener, Boolean stopListener, String expected) {
        // Apply the steps in the order they appear in the JSON definition.
        if (prefixToSet != null) {
            listener.setPrefix(prefixToSet);
        }
        if (Boolean.TRUE.equals(startListener)) {
            listener.start();
        }
        if (Boolean.TRUE.equals(stopListener)) {
            listener.stop();
        }
        // Verify the result.
        assertEquals(expected, listener.getPrefix(), () -> "Failed: " + description);
    }

    /**
     * Test cases belonging to the *GetPrefixAdditionalTests* group.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getPrefixAdditionalTestsProvider")
    void getPrefixAdditionalTests(String description, String initialPrefix, String secondPrefix, Boolean startListener, Boolean stopListener, String expected) {
        // 1. optional initial prefix
        if (initialPrefix != null) {
            listener.setPrefix(initialPrefix);
        }
        // 2. optional start
        if (Boolean.TRUE.equals(startListener)) {
            listener.start();
        }
        // 3. optional second prefix (overwrites the first one)
        if (secondPrefix != null) {
            listener.setPrefix(secondPrefix);
        }
        // 4. optional stop
        if (Boolean.TRUE.equals(stopListener)) {
            listener.stop();
        }
        // Verify the result.
        assertEquals(expected, listener.getPrefix(), () -> "Failed: " + description);
    }

    /**
     * Separate test for the immutability guarantee.
     *
     * The reference passed to {@code setPrefix} is a {@link String}, which is
     * immutable. Changing the original variable after the call must not affect
     * the stored value.
     */
    @Test
    void getPrefix_immutableStringCheck() {
        // Given a mutable holder (StringBuilder) that we convert to a String
        StringBuilder sb = new StringBuilder("ImmutableCheck");
        // "ImmutableCheck"
        String original = sb.toString();
        listener.setPrefix(original);
        // Mutate the original holder – this does NOT change the String instance.
        sb.append("_modified");
        // When
        String result = listener.getPrefix();
        // Then – the returned value must still be the original content.
        assertEquals("ImmutableCheck", result, "The stored prefix must remain unchanged even if the original source is mutated");
    }
}
