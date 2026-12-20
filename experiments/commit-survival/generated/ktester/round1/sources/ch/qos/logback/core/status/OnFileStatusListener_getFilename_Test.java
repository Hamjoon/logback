package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OnFileStatusListener_getFilename_Test {

    private OnFileStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        listener = new OnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        listener = null;
    }

    /**
     * Provides a stream of arguments: the value passed to {@code setFilename}
     * and the expected result from {@code getFilename()}.
     *
     * The data corresponds to the groups:
     * - normal string
     * - empty string
     * - null
     * - whitespace string
     * - relative path
     * - very long string (100 'a's)
     */
    private static Stream<Arguments> filenameProvider() {
        // 100 characters of 'a'
        String longString = "a".repeat(100);
        return Stream.of(// No filename set – already covered by a dedicated test above
        // Normal string
        Arguments.of("application.log", "application.log"), // Empty string
        Arguments.of("", ""), // Null value
        Arguments.of(null, null), // Whitespace (leading & trailing spaces)
        Arguments.of("  leading and trailing  ", "  leading and trailing  "), // Relative path with directories
        Arguments.of("log/2023/01/01.log", "log/2023/01/01.log"), // Very long filename
        Arguments.of(longString, longString));
    }

    @Test
    @DisplayName("getFilename returns the value set via setFilename")
    void testGetFilenameReturnsSetValue() {
        // given
        String expectedFilename = "logs/app.log";
        listener.setFilename(expectedFilename);
        // when
        String actualFilename = listener.getFilename();
        // then
        assertEquals(expectedFilename, actualFilename, "getFilename should return the filename that was set");
    }

    @Test
    @DisplayName("getFilename returns null when no filename has been set")
    void testGetFilenameReturnsNullWhenNotSet() {
        // given: a freshly created listener (no filename set)
        // when
        String actualFilename = listener.getFilename();
        // then
        assertNull(actualFilename, "getFilename should return null if setFilename has not been called");
    }

    @ParameterizedTest(name = "[{index}] setFilename({0}) → getFilename() = {1}")
    @MethodSource("filenameProvider")
    @DisplayName("getFilename returns exactly the value supplied to setFilename")
    void testGetFilenameVariousScenarios(String setValue, String expected) {
        // given
        listener.setFilename(setValue);
        // when
        String actual = listener.getFilename();
        // then
        assertEquals(expected, actual, () -> "Expected getFilename() to return " + String.valueOf(expected));
    }

    @Test
    @DisplayName("getFilename reflects the most recent value after multiple sets")
    void testGetFilenameAfterMultipleSets() {
        // given
        listener.setFilename("first.log");
        // overwrite
        listener.setFilename("second.log");
        // when
        String actual = listener.getFilename();
        // then
        assertEquals("second.log", actual, "getFilename should return the last value set via setFilename");
    }

    @Test
    @DisplayName("filename remains unchanged across start() and stop() lifecycle")
    void testGetFilenameAfterLifecycleMethods() {
        // given: set filename before any lifecycle calls
        listener.setFilename("temp.log");
        // when: invoke lifecycle methods
        // may initialise PrintStream etc.
        listener.start();
        // stop may close resources
        listener.stop();
        // then: filename should be unchanged
        assertEquals("temp.log", listener.getFilename(), "Filename should stay the same after start() and stop() invocations");
    }
}