package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class SerializeModelModel_setFile_Test {

    /**
     * Instance of the class under test.
     */
    private SerializeModelModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        model = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the garbage collector in long test suites.
        model = null;
    }

    /**
     * Provides a stream of arguments for the simple {@code setFile} / {@code getFile}
     * verification. Each argument consists of:
     * <ul>
     *   <li>the value passed to {@code setFile}</li>
     *   <li>the expected value returned by {@code getFile}</li>
     *   <li>a short description used as the display name</li>
     * </ul>
     */
    private static Stream<Arguments> simpleSetFileProvider() {
        return Stream.of(// Standard non‑empty value
        Arguments.of("config.xml", "config.xml", "Standard case: non‑empty file name"), // Empty string
        Arguments.of("", "", "Edge case: empty string"), // Whitespace only
        Arguments.of("   ", "   ", "Whitespace‑only string"), // Very long name with special characters
        Arguments.of("a_very_long_file_name_that_exceeds_normal_lengths_and_contains_special_chars_!@#$%^&*()_+.txt", "a_very_long_file_name_that_exceeds_normal_lengths_and_contains_special_chars_!@#$%^&*()_+.txt", "Stress case: long name with specials"), // Unicode characters
        Arguments.of("文件.xml", "文件.xml", "Unicode case"), // Path with separators
        Arguments.of("dir/subdir/file.cfg", "dir/subdir/file.cfg", "Path separator case"), // Newline character inside the name
        Arguments.of("config\n.xml", "config\n.xml", "Newline character case"), // Leading / trailing spaces
        Arguments.of("  config.xml  ", "  config.xml  ", "Leading/trailing whitespace case"), // Control character (tab) at the beginning
        Arguments.of("\tconfig.xml", "\tconfig.xml", "Control character (tab) case"), // Single character name
        Arguments.of("a", "a", "Minimal length case"));
    }

    @Test
    @DisplayName("setFile stores the given non‑null value")
    void setFile_ShouldStoreGivenValue() {
        // GIVEN
        String expectedFile = "logs/app.log";
        // WHEN
        model.setFile(expectedFile);
        // THEN
        assertEquals(expectedFile, model.getFile(), "The file name set via setFile should be returned by getFile");
    }

    @Test
    @DisplayName("setFile accepts null and getFile returns null")
    void setFile_ShouldAllowNullValue() {
        // GIVEN
        String expectedFile = null;
        // WHEN
        model.setFile(expectedFile);
        // THEN
        assertNull(model.getFile(), "When setFile is called with null, getFile should return null");
    }

    @Test
    @DisplayName("setFile can be called multiple times, last value wins")
    void setFile_MultipleInvocations_LastValueIsRetained() {
        // GIVEN
        String firstFile = "first.log";
        String secondFile = "second.log";
        // WHEN
        model.setFile(firstFile);
        model.setFile(secondFile);
        // THEN
        assertEquals(secondFile, model.getFile(), "The most recent call to setFile should overwrite the previous value");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("simpleSetFileProvider")
    @DisplayName("setFile stores the given value and getFile returns it")
    void setFile_ShouldStoreAndReturnValue(String input, String expected, String _displayName) {
        // WHEN
        model.setFile(input);
        // THEN
        assertEquals(expected, model.getFile(), () -> "Expected getFile() to return the value set via setFile");
    }

    @Test
    @DisplayName("Overwrite case: second call overwrites the first")
    void setFile_OverwriteCase() {
        // GIVEN
        model.setFile("first.txt");
        // WHEN
        model.setFile("second.txt");
        // THEN
        assertEquals("second.txt", model.getFile(), "After two different setFile calls, the last value must be retained");
    }

    @Test
    @DisplayName("Transition case: null followed by non‑null")
    void setFile_NullThenNonNull() {
        // GIVEN
        model.setFile(null);
        // WHEN
        model.setFile("new.xml");
        // THEN
        assertEquals("new.xml", model.getFile(), "A non‑null value after a null should replace the null");
    }

    @Test
    @DisplayName("Overwrite with empty string")
    void setFile_NonNullThenEmpty() {
        // GIVEN
        model.setFile("temp.xml");
        // WHEN
        model.setFile("");
        // THEN
        assertEquals("", model.getFile(), "An empty string should overwrite a previous non‑empty value");
    }

    @Test
    @DisplayName("Idempotent case: same value set twice")
    void setFile_Idempotent() {
        // GIVEN
        model.setFile("repeat.txt");
        // WHEN
        model.setFile("repeat.txt");
        // THEN
        assertEquals("repeat.txt", model.getFile(), "Setting the same value twice must leave the state unchanged");
    }
}
