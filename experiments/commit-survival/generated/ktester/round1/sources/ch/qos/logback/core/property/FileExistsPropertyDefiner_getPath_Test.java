package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;
import java.util.stream.Stream;

class FileExistsPropertyDefiner_getPath_Test {

    /**
     * Instance of the class under test.
     */
    private FileExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        definer = new FileExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference (optional, helps GC in large suites).
        definer = null;
    }

    /**
     * Supplies the test data for {@link #getPath_BasicGetterBehavior}.
     */
    static Stream<Arguments> getterBehaviorScenarios() {
        return Stream.of(// 1. No path set – should return null
        Arguments.of("Getter returns null when no path has been set", (Consumer<FileExistsPropertyDefiner>) d -> {
        }, /* no setPath call */
        null), // 2. Normal absolute path
        Arguments.of("Getter returns the exact string set via setPath(\"/tmp/logs\")", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("/tmp/logs"), "/tmp/logs"), // 3. Empty string
        Arguments.of("Getter returns empty string when setPath(\"\") is called", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath(""), ""), // 4. Whitespace‑only string
        Arguments.of("Getter returns whitespace‑only string unchanged", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("   "), "   "), // 5. Windows style path with backslashes
        Arguments.of("Getter returns Windows style path unchanged", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("C:\\Program Files\\App"), "C:\\Program Files\\App"), // 6. Path containing special characters
        Arguments.of("Getter returns path with special characters unchanged", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("/path/with/special/!@#$%^&*()_+"), "/path/with/special/!@#$%^&*()_+"));
    }

    /**
     * Supplies the test data for {@link #getPath_EdgeAndRobustnessCases}.
     */
    static Stream<Arguments> edgeRobustnessScenarios() {
        // Helper to generate a very long string (10,000 'a' characters)
        String longPath = "/very/long/path/" + "a".repeat(10_000);
        return Stream.of(// 1. setPath(null) should store null
        Arguments.of("Getter returns null after setPath(null)", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath(null), null), // 2. Relative path – no normalization
        Arguments.of("Getter returns relative path \"./logs/app.log\" unchanged", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("./logs/app.log"), "./logs/app.log"), // 3. Path containing a newline character
        Arguments.of("Getter preserves newline character inside the path", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("/tmp/\nnewline"), "/tmp/\nnewline"), // 4. Unicode characters in path
        Arguments.of("Getter returns path with Unicode characters unchanged", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("/tmp/路径/文件"), "/tmp/路径/文件"), // 5. Extremely long path string
        Arguments.of("Getter returns extremely long path without truncation", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath(longPath), longPath), // 6. Path ending with a forward slash
        Arguments.of("Getter returns path ending with '/' unchanged", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("/tmp/logs/"), "/tmp/logs/"), // 7. Windows style path ending with a backslash
        Arguments.of("Getter returns Windows path ending with '\\' unchanged", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("C:\\Program Files\\App\\"), "C:\\Program Files\\App\\"), // 8. Setting the path twice – last value wins
        Arguments.of("Getter returns the most recent value after multiple setPath calls", (Consumer<FileExistsPropertyDefiner>) d -> {
            d.setPath("/tmp/old");
            d.setPath("/tmp/logs");
        }, "/tmp/logs"), // 9. Resetting to empty string after a non‑empty value
        Arguments.of("Getter returns empty string after resetting with setPath(\"\")", (Consumer<FileExistsPropertyDefiner>) d -> {
            d.setPath("/tmp/previous");
            d.setPath("");
        }, ""), // 10. Path with leading and trailing spaces
        Arguments.of("Getter preserves leading and trailing whitespace", (Consumer<FileExistsPropertyDefiner>) d -> d.setPath("   leading and trailing spaces   "), "   leading and trailing spaces   "));
    }

    @Test
    @DisplayName("getPath() returns null when no path has been set")
    void getPathReturnsNullWhenUnset() {
        // Given: a newly created FileExistsPropertyDefiner (setUp already did this)
        // When
        String actual = definer.getPath();
        // Then
        assertNull(actual, "Expected getPath() to return null before any value is set");
    }

    @Test
    @DisplayName("getPath() returns the value previously set via setPath(String)")
    void getPathReturnsValueSetBySetter() {
        // Given
        String expectedPath = "/tmp/someFile.txt";
        definer.setPath(expectedPath);
        // When
        String actual = definer.getPath();
        // Then
        assertEquals(expectedPath, actual, "getPath() should return the exact string that was supplied to setPath()");
    }

    @Test
    @DisplayName("getPath() returns an empty string when setPath(\"\") is called")
    void getPathReturnsEmptyStringWhenSetToEmpty() {
        // Given
        String expectedPath = "";
        definer.setPath(expectedPath);
        // When
        String actual = definer.getPath();
        // Then
        assertEquals(expectedPath, actual, "getPath() should correctly handle an empty string as the path");
    }

    /**
     * Verifies that {@code getPath()} returns exactly the value that was
     * supplied via {@code setPath(...)} (or {@code null} when nothing was set).
     *
     * @param description textual description of the scenario (used for readability)
     * @param setup       a {@link Consumer} that prepares the {@code definer}
     * @param expected    the expected result from {@code getPath()}
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getterBehaviorScenarios")
    void getPath_BasicGetterBehavior(String description, Consumer<FileExistsPropertyDefiner> setup, String expected) {
        // Given – the scenario-specific state
        setup.accept(definer);
        // When
        String actual = definer.getPath();
        // Then
        assertEquals(expected, actual, () -> "Unexpected getPath() result for scenario: " + description);
    }

    /**
     * Tests that {@code getPath()} faithfully returns values that are
     * unusual, extreme or potentially problematic, confirming that the
     * getter performs no validation or transformation.
     *
     * @param description textual description of the scenario
     * @param setup       a {@link Consumer} that prepares the {@code definer}
     * @param expected    the expected result from {@code getPath()}
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeRobustnessScenarios")
    void getPath_EdgeAndRobustnessCases(String description, Consumer<FileExistsPropertyDefiner> setup, String expected) {
        // Given – prepare the object according to the scenario
        setup.accept(definer);
        // When
        String actual = definer.getPath();
        // Then
        assertEquals(expected, actual, () -> "Unexpected getPath() result for edge case: " + description);
    }
}
