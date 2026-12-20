package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
        // Explicitly drop the reference – helps the GC in larger test suites.
        definer = null;
    }

    /**
     * Supplies test arguments for {@link #getPath_VariousInputs(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the value passed to {@code setPath}
     *         and the second element is the expected result from {@code getPath()}.
     */
    private static Stream<Arguments> providePathValues() {
        return Stream.of(// Normal absolute path
        Arguments.of("/tmp/logs/app.log", "/tmp/logs/app.log"), // Empty string – should be stored unchanged
        Arguments.of("", ""), // Whitespace‑only string – should be stored unchanged
        Arguments.of("   ", "   "), // Explicit null – getPath() must return null
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getPath() returns null when no path has been set")
    void getPath_ReturnsNull_IfNotSet() {
        // Given: a newly created FileExistsPropertyDefiner (set up in @BeforeEach)
        // When
        String actual = definer.getPath();
        // Then
        assertNull(actual, "Expected getPath() to return null when no path was set");
    }

    @Test
    @DisplayName("getPath() returns the exact value supplied via setPath")
    void getPath_ReturnsValue_ThatWasSet() {
        // Given
        String expectedPath = "/tmp/someFile.txt";
        definer.setPath(expectedPath);
        // When
        String actual = definer.getPath();
        // Then
        assertEquals(expectedPath, actual, "getPath() should return the same string that was passed to setPath()");
    }

    @Test
    @DisplayName("getPath() reflects the latest value after multiple setPath calls")
    void getPath_ReflectsLatestSetValue() {
        // Given
        definer.setPath("first/path");
        definer.setPath("second/path");
        // When
        String actual = definer.getPath();
        // Then
        assertEquals("second/path", actual, "getPath() should reflect the most recent value supplied to setPath()");
    }

    /**
     * Parameterized test that covers a variety of {@code setPath} inputs,
     * including normal paths, empty strings, whitespace‑only strings and {@code null}.
     *
     * The expected result is exactly the value that was passed to {@code setPath},
     * or {@code null} when {@code null} is supplied.
     */
    @ParameterizedTest(name = "[{index}] setPath({0}) → expected getPath() = {1}")
    @MethodSource("providePathValues")
    @DisplayName("getPath() returns the value that was set (including edge cases)")
    void getPath_VariousInputs(String input, String expected) {
        // When
        definer.setPath(input);
        String actual = definer.getPath();
        // Then
        assertEquals(expected, actual, () -> "After setPath(" + String.valueOf(input) + "), getPath() should return " + String.valueOf(expected));
    }
}
