package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class NamedComponentModel_getName_Test {

    private NamedComponentModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new NamedComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and make sure no stray references remain.
        model = null;
    }

    /**
     * Supplies the arguments for {@link #groupOne_getName_returnsExpectedValue}.
     */
    private static Stream<Arguments> provideGroupOneCases() {
        return Stream.of(// No name ever set → null
        Arguments.of(new String[] {}, null, "When a newly instantiated NamedComponentModel has never had its name set, getName() should return null."), // Simple non‑null name
        Arguments.of(new String[] { "TestComponent" }, "TestComponent", "After calling setName(\"TestComponent\"), getName() must return the exact string that was set."), // Empty string
        Arguments.of(new String[] { "" }, "", "Setting the name to an empty string should be reflected unchanged by getName()."), // Whitespace only
        Arguments.of(new String[] { "   " }, "   ", "Whitespace characters are valid name content; getName() should return the whitespace string unchanged."), // Special characters
        Arguments.of(new String[] { "!@#$%" }, "!@#$%", "Special characters are allowed; after setName(\"!@#$%\"), getName() must return the same special‑character string."), // Explicit null assignment
        Arguments.of(new String[] { null }, null, "If setName(null) is invoked, the internal name field becomes null and getName() should return null."));
    }

    /**
     * Supplies the arguments for {@link #groupTwo_getName_returnsExpectedValue}.
     */
    private static Stream<Arguments> provideGroupTwoCases() {
        return Stream.of(// Single character name
        Arguments.of(new String[] { "a" }, "a", "After setting name to \"a\", getName() should return \"a\"."), // Newline and tab characters
        Arguments.of(new String[] { "\n\t" }, "\n\t", "Setting the name to a string containing newline and tab characters should be reflected unchanged by getName()."), // Unicode emojis
        Arguments.of(new String[] { "😀🚀" }, "😀🚀", "Unicode characters (emoji) are allowed; after setName(\"😀🚀\"), getName() must return the same Unicode string."), // Overwrite previous name
        Arguments.of(new String[] { "First", "Second" }, "Second", "After calling setName(\"First\") followed by setName(\"Second\"), getName() should return the most recent name \"Second\"."), // Null after a non‑null name
        Arguments.of(new String[] { "NonNull", null }, null, "If setName(null) is called after a non‑null name was set, getName() should return null."));
    }

    @Test
    @DisplayName("getName() returns null when no name has been set")
    void shouldReturnNullWhenNameNotSet() {
        // Given – a newly created NamedComponentModel (set up in @BeforeEach)
        // When
        String actualName = model.getName();
        // Then
        assertNull(actualName, "Expected name to be null when it has not been set");
    }

    @Test
    @DisplayName("getName() returns the exact value set via setName(String)")
    void shouldReturnSetName() {
        // Given
        String expected = "myComponent";
        // When
        model.setName(expected);
        String actual = model.getName();
        // Then
        assertEquals(expected, actual, "The getter should return the name that was set");
    }

    @Test
    @DisplayName("getName() works with an empty string")
    void shouldHandleEmptyString() {
        // Given
        String expected = "";
        // When
        model.setName(expected);
        String actual = model.getName();
        // Then
        assertEquals(expected, actual, "The getter should correctly return an empty string");
    }

    @Test
    @DisplayName("getName() works with special characters")
    void shouldHandleSpecialCharacters() {
        // Given
        String expected = "Comp!@# $%^&*()_+|";
        // When
        model.setName(expected);
        String actual = model.getName();
        // Then
        assertEquals(expected, actual, "The getter should correctly return a name containing special characters");
    }

    /**
     * Executes all test cases belonging to the first group.
     *
     * @param inputs      the sequence of arguments passed to {@code setName};
     *                    an empty array means {@code setName} is never called.
     * @param expected    the value that {@code getName()} is expected to return.
     * @param description textual description of the scenario (used as test name).
     */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("provideGroupOneCases")
    void groupOne_getName_returnsExpectedValue(String[] inputs, String expected, String description) {
        // Apply each setName call in order (if any)
        for (String name : inputs) {
            model.setName(name);
        }
        // Verify the getter reflects the last state
        assertEquals(expected, model.getName(), description);
    }

    /**
     * Executes all test cases belonging to the second group.
     *
     * @param inputs      sequence of {@code setName} arguments (may contain several calls).
     * @param expected    expected result from {@code getName()} after the last call.
     * @param description description of the scenario.
     */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("provideGroupTwoCases")
    void groupTwo_getName_returnsExpectedValue(String[] inputs, String expected, String description) {
        for (String name : inputs) {
            model.setName(name);
        }
        assertEquals(expected, model.getName(), description);
    }
}
