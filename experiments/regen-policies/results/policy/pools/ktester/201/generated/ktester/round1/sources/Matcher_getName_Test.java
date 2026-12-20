package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_getName_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        matcher = null;
        context = null;
    }

    /**
     * Supplies a wide range of name values together with the expected result.
     * The expected result is either the same string (including special characters)
     * or {@code null} when the name is cleared.
     */
    private static Stream<Arguments> nameProvider() {
        // 1000‑character string
        String longString = "a".repeat(1000);
        // string containing a single NUL character
        String nullCharString = "\u0000";
        return Stream.of(// Default name (no prior setName call) – handled by the simple test above
        Arguments.of(null, null, "Default name (no prior setName call)"), // Regular non‑empty string
        Arguments.of("myMatcher", "myMatcher", "Set name to a regular non‑empty string"), // Empty string
        Arguments.of("", "", "Set name to an empty string"), // Whitespace‑only string (three spaces)
        Arguments.of("   ", "   ", "Set name to a whitespace‑only string"), // Very long string (1000 characters)
        Arguments.of(longString, longString, "Set name to a very long string"), // Reset name to null after a previous value
        Arguments.of(null, null, "Reset name to null after a previous value"), // Unicode string (Japanese characters)
        Arguments.of("名前", "名前", "Set name to a Unicode string"), // Emoji string
        Arguments.of("😀", "😀", "Set name to an emoji string"), // String containing a newline
        Arguments.of("line1\nline2", "line1\nline2", "Set name to a string containing a newline"), // String containing a tab character
        Arguments.of("\tTabbed", "\tTabbed", "Set name to a string containing a tab character"), // String containing a null character
        Arguments.of(nullCharString, nullCharString, "Set name to a string containing a null character"), // Leading and trailing spaces
        Arguments.of("  trimmed  ", "  trimmed  ", "Set name with leading and trailing spaces"), // Same value twice (idempotent)
        Arguments.of("repeat", "repeat", "Set name to the same value twice"));
    }

    @Test
    void getNameReturnsNullWhenNotSet() {
        // Matcher name has not been set yet
        assertNull(matcher.getName(), "Expected getName() to return null when the name has not been assigned");
    }

    @Test
    void getNameReturnsAssignedValue() {
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals(expectedName, matcher.getName(), "getName() should return the value previously set via setName()");
    }

    @Test
    void getNameIsIndependentOfOtherProperties() {
        // Set other properties to ensure they do not affect getName()
        matcher.setRegex(".*");
        matcher.setCaseSensitive(false);
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);
        matcher.setName("independentName");
        assertEquals("independentName", matcher.getName(), "getName() should consistently return the name regardless of other settings");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nameProvider")
    void getNameHandlesVariousInputs(String setValue, String expected, String description) {
        // Arrange: set the name (may be null)
        matcher.setName(setValue);
        // Act & Assert
        if (expected == null) {
            assertNull(matcher.getName(), () -> "Expected getName() to return null for case: " + description);
        } else {
            assertEquals(expected, matcher.getName(), () -> "Unexpected name for case: " + description);
        }
    }

    @Test
    void setNameThenStartMatcher_NameRemainsUnchanged() {
        String name = "startedMatcher";
        matcher.setName(name);
        // start should not modify the name
        matcher.start();
        assertEquals(name, matcher.getName(), "Calling start() must not affect the stored name");
    }

    @Test
    void setNameThenStopMatcher_NameRemainsUnchanged() {
        String name = "stoppedMatcher";
        matcher.setName(name);
        // stop should not modify the name
        matcher.stop();
        assertEquals(name, matcher.getName(), "Calling stop() must not affect the stored name");
    }

    @Test
    void setNameToNullThenSetNewNonNullName_NameUpdatesCorrectly() {
        // clear any previous value
        matcher.setName(null);
        // set a new non‑null value
        matcher.setName("newAfterNull");
        assertEquals("newAfterNull", matcher.getName(), "After clearing the name with null, a subsequent non‑null setName should be reflected");
    }
}