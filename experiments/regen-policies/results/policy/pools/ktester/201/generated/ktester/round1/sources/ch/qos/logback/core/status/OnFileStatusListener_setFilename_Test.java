package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.List;

class OnFileStatusListener_setFilename_Test {

    /**
     * Instance under test – created fresh before each test method.
     */
    private OnFileStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        listener = new OnFileStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        listener = null;
    }

    /**
     * Provides test data for the {@code setFilename} group.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a {@link List} of filenames to feed to {@code setFilename}
     *       (normally a single element, but can contain several for the
     *       “multiple successive calls” case)</li>
     *   <li>the expected result of {@link OnFileStatusListener#getFilename()}</li>
     *   <li>a description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> setFilenameProvider() {
        return Stream.of(Arguments.of(List.of("application.log"), "application.log", "Typical usage: normal filename"), Arguments.of(List.of(""), "", "Edge case: empty string"), Arguments.of(List.of((String) null), null, "Edge case: null filename"), Arguments.of(List.of("a_very_long_filename_that_exceeds_normal_lengths_1234567890.log"), "a_very_long_filename_that_exceeds_normal_lengths_1234567890.log", "Stress test: very long filename"), Arguments.of(List.of("special_çø∂é_文件.log"), "special_çø∂é_文件.log", "Unicode test: non‑ASCII characters"));
    }

    private static Stream<Arguments> setFilenameAdditionalProvider() {
        return Stream.of(Arguments.of(List.of("   "), "   ", "Whitespace‑only string"), Arguments.of(List.of("my log.txt"), "my log.txt", "Filename with internal spaces"), Arguments.of(List.of("logs/app.log"), "logs/app.log", "Path‑like filename with separator"), Arguments.of(List.of("  config.log  "), "  config.log  ", "Leading/trailing whitespace preserved"), Arguments.of(List.of("./relative.log"), "./relative.log", "Relative path notation"), Arguments.of(List.of("a"), "a", "Very short filename (single character)"), Arguments.of(List.of("\nlog.txt"), "\nlog.txt", "Filename starting with newline control character"), // Multiple successive calls – the last value should win
        Arguments.of(List.of("first.log", "second.log"), "second.log", "Multiple successive calls – last value retained"));
    }

    @Test
    @DisplayName("Initial filename is null")
    void initialFilenameIsNull() {
        // given – a freshly created listener (setupBeforeEach)
        // when – we query the filename
        String actual = listener.getFilename();
        // then – it should be null because nothing has been set yet
        assertNull(actual, "Filename should be null before any call to setFilename");
    }

    @Test
    @DisplayName("setFilename stores the provided value")
    void setFilenameStoresValue() {
        // given
        String expected = "log-output.txt";
        // when
        listener.setFilename(expected);
        // then – the getter must return the same value
        assertEquals(expected, listener.getFilename(), "getFilename should return the value supplied to setFilename");
    }

    @Test
    @DisplayName("setFilename accepts null")
    void setFilenameAcceptsNull() {
        // given
        String expected = null;
        // when
        listener.setFilename(expected);
        // then
        assertNull(listener.getFilename(), "getFilename should return null when setFilename is called with null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("setFilenameProvider")
    @DisplayName("setFilename – various valid inputs")
    void setFilename_VariousInputs(List<String> inputs, String expected, String description) {
        // Apply each input sequentially (normally just one)
        for (String fn : inputs) {
            listener.setFilename(fn);
        }
        // Verify the final stored value
        assertEquals(expected, listener.getFilename(), () -> "After setFilename calls, getFilename() should return expected value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("setFilenameAdditionalProvider")
    @DisplayName("setFilename – additional edge cases")
    void setFilename_AdditionalCases(List<String> inputs, String expected, String description) {
        // Feed each filename in order; the last call determines the final state
        for (String fn : inputs) {
            listener.setFilename(fn);
        }
        assertEquals(expected, listener.getFilename(), () -> "After processing inputs, getFilename() should match expected");
    }
}
