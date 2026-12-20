package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class SerializeModelModel_getFile_Test {

    /**
     * Instance under test, created before each test method.
     */
    private SerializeModelModel model;

    @BeforeEach
    void setupBeforeEach() {
        // The class has a default constructor (inherited from Model), so we can instantiate it directly.
        model = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        model = null;
    }

    /**
     * Supplies test arguments for {@link #setFileThenGetFile(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the value
     * passed to {@code setFile} and the second element is the expected result of {@code getFile}.
     */
    private static Stream<Arguments> provideFileValues() {
        // 5 000 characters long
        String longString = "L".repeat(5_000);
        return Stream.of(arguments("example.txt", "example.txt"), // empty string
        arguments("", ""), // whitespace only
        arguments("   ", "   "), // explicit null
        arguments(null, null), // very long string
        arguments(longString, longString));
    }

    @Test
    @DisplayName("getFile() returns null when no file has been set")
    void getFileReturnsNullWhenUnset() {
        // Given: a freshly constructed SerializeModelModel (set up in @BeforeEach)
        // When
        String result = model.getFile();
        // Then
        assertNull(result, "Expected getFile() to return null when the file has not been set");
    }

    @Test
    @DisplayName("getFile() returns the value set via setFile(String)")
    void getFileReturnsValueSetBySetter() {
        // Given
        String expectedFile = "example.logback.xml";
        model.setFile(expectedFile);
        // When
        String actualFile = model.getFile();
        // Then
        assertEquals(expectedFile, actualFile, "getFile() should return the same value that was provided to setFile(String)");
    }

    @Test
    @DisplayName("setFile(null) results in getFile() returning null")
    void setFileNullResultsInNull() {
        // Given
        model.setFile(null);
        // When
        String result = model.getFile();
        // Then
        assertNull(result, "After setting file to null, getFile() should return null");
    }

    /**
     * Parameterized test that verifies {@code getFile()} returns exactly the value
     * supplied to {@code setFile(String)} for a variety of inputs.
     *
     * The test data includes:
     * <ul>
     *   <li>a normal filename</li>
     *   <li>an empty string</li>
     *   <li>a whitespace‑only string</li>
     *   <li>a {@code null} value</li>
     *   <li>a very long string (5 000 characters)</li>
     * </ul>
     */
    @ParameterizedTest(name = "setFile(\"{0}\") → getFile() returns \"{1}\"")
    @MethodSource("provideFileValues")
    @DisplayName("setFile() followed by getFile() returns the same value")
    void setFileThenGetFile(String input, String expected) {
        // When
        model.setFile(input);
        String actual = model.getFile();
        // Then
        assertEquals(expected, actual, () -> "Expected getFile() to return the value set via setFile(): " + expected);
    }

    /**
     * Verifies that the most recent call to {@code setFile(String)} wins.
     * The test sets the file twice and checks that {@code getFile()} returns
     * the value from the second call.
     */
    @Test
    @DisplayName("Multiple updates – getFile() reflects the latest setFile() value")
    void getFileMultipleUpdates() {
        // Given
        model.setFile("first.txt");
        model.setFile("second.txt");
        // When
        String result = model.getFile();
        // Then
        assertEquals("second.txt", result, "After multiple setFile() calls, getFile() should return the most recent value");
    }
}
