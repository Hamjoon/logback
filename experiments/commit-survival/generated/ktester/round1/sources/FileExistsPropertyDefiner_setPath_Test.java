package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileExistsPropertyDefiner_setPath_Test {

    private FileExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        definer = new FileExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        definer = null;
    }

    /**
     * Supplies the various inputs described in the JSON test cases.
     *
     * @return a stream of arguments: (inputPath, expectedPath, description)
     */
    private static Stream<Arguments> providePathValues() {
        // 10 KB string of 'a'
        String longString = "a".repeat(10_000);
        return Stream.of(// typical absolute Unix path
        Arguments.of("/usr/local/logs/app.log", "/usr/local/logs/app.log", "Assign a typical absolute Unix path and verify that getPath() returns the exact same string."), // relative path
        Arguments.of("logs/app.log", "logs/app.log", "Assign a relative path and ensure the setter stores it unchanged."), // empty string
        Arguments.of("", "", "Assign an empty string; the field should hold the empty value without throwing an exception."), // null value
        Arguments.of(null, null, "Assign null; the setter should accept it and getPath() should return null."), // leading/trailing whitespace
        Arguments.of("   /tmp/space.txt   ", "   /tmp/space.txt   ", "Assign a path that contains leading and trailing whitespace to verify that the setter does not trim the value."), // Windows‑style path with spaces and special characters
        Arguments.of("C:\\temp\\my file @#$%.txt", "C:\\temp\\my file @#$%.txt", "Assign a Windows‑style path containing spaces and special characters; the exact string should be stored."), // very long string (10 KB)
        Arguments.of(longString, longString, "Assign a very long path (10 KB) to test that the setter can handle large strings without truncation or errors."), // second call overwrites first – handled in a dedicated test method
        // (included here with the first value, the second call will be verified separately)
        Arguments.of("first/path", "first/path", "Initial assignment for overwrite test (the second call will replace this value)."));
    }

    @Test
    void setPath_shouldStoreGivenPath() {
        // GIVEN
        String expectedPath = "/some/interesting/path.txt";
        // WHEN
        definer.setPath(expectedPath);
        // THEN
        // The field is package‑private, so we can read it directly.
        assertEquals(expectedPath, definer.path, "The path field should contain the value passed to setPath()");
        // Additionally verify that the public getter (if implemented) returns the same value.
        // This is defensive: if getPath() is later changed, the test still validates behaviour.
        assertEquals(expectedPath, definer.getPath(), "getPath() should return the value previously set via setPath()");
    }

    /**
     * Parameterized test that verifies {@code setPath} stores the exact value
     * supplied, regardless of its content.
     *
     * @param inputPath   the argument passed to {@code setPath}
     * @param expected    the value we expect to retrieve via {@code getPath()}
     * @param description textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("providePathValues")
    void setPath_assignsValueCorrectly(String inputPath, String expected, String description) {
        // WHEN
        definer.setPath(inputPath);
        // THEN
        // Direct field access (package‑private) confirms the internal state.
        assertEquals(expected, definer.path, "The internal 'path' field should contain the value passed to setPath()");
        // Public getter should expose the same value.
        assertEquals(expected, definer.getPath(), "getPath() should return the value previously set via setPath()");
    }

    /**
     * Verifies that a second invocation of {@code setPath} overwrites the previous value.
     */
    @Test
    void setPath_secondCallOverwritesPreviousValue() {
        // GIVEN first value
        String first = "first/path";
        definer.setPath(first);
        assertEquals(first, definer.getPath(), "Pre‑condition: getPath() should return the first value.");
        // WHEN second value is set
        String second = "second/path";
        definer.setPath(second);
        // THEN the internal state and getter reflect the second value
        assertEquals(second, definer.path, "The internal 'path' field should be overwritten by the second setPath call.");
        assertEquals(second, definer.getPath(), "getPath() should return the most recently set value.");
    }
}
