package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IncludeModel_getFile_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up instance reference
        includeModel = null;
    }

    /**
     * Supplies the arguments for {@link #getFileVariousScenarios(String, String, boolean, String)}.
     *
     * Each {@code Arguments} instance encodes:
     * <ul>
     *   <li>initialFile – the argument for {@code setFile()}</li>
     *   <li>expected – the value we expect {@code getFile()} to return</li>
     *   <li>resetAfterPrevious – {@code true} only for the “null after previous value” case</li>
     *   <li>description – a short explanation of the scenario</li>
     * </ul>
     */
    private static Stream<Arguments> fileProvider() {
        // Helper to generate a long string (10,000 characters)
        String longFileName = "a".repeat(10_000);
        return Stream.of(// Default null (already covered by a dedicated test, but kept for completeness)
        Arguments.of(null, null, false, "When the IncludeModel instance is created and no file is set, getFile() should return null."), // Normal non‑null value
        Arguments.of("config.xml", "config.xml", false, "After setting a non‑null file path via setFile(\"config.xml\"), getFile() must return the exact string."), // Empty string
        Arguments.of("", "", false, "When the file field is set to an empty string, getFile() should return an empty string."), // Whitespace‑only string
        Arguments.of("   ", "   ", false, "When the file field is set to a string containing only whitespace characters, getFile() should return that whitespace unchanged."), // Windows‑style absolute path
        Arguments.of("C:\\configs\\app-config.xml", "C:\\configs\\app-config.xml", false, "When a Windows‑style absolute path is set, getFile() must return the same path string unchanged."), // Unix‑style path with relative components
        Arguments.of("/var/logback/include/../include/config.yml", "/var/logback/include/../include/config.yml", false, "When a Unix‑style path containing relative components is set, getFile() should return the exact string without normalising it."), // Unicode characters in file name
        Arguments.of("config-ßßß.xml", "config-ßßß.xml", false, "When the file name contains non‑ASCII Unicode characters, getFile() must preserve and return those characters unchanged."), // Special punctuation characters
        Arguments.of("config_!@#$%^&*()_+.xml", "config_!@#$%^&*()_+.xml", false, "When the file string includes a variety of special punctuation characters, getFile() should return the exact same string."), // Very long file name (10,000 characters)
        Arguments.of(longFileName, longFileName, false, "When a very long file name (10,000 characters) is set, getFile() must return the full string without truncation."), // Reset to null after a previous non‑null value
        Arguments.of(null, null, true, "After a previous non‑null value has been set, explicitly setting the file field to null via setFile(null) should cause getFile() to return null."));
    }

    @Test
    @DisplayName("getFile() should return null when file property is not set")
    void getFileReturnsNullWhenNotSet() {
        // Given – a newly created IncludeModel (setup in @BeforeEach)
        // When
        String result = includeModel.getFile();
        // Then
        assertNull(result, "Expected getFile() to return null when no file has been set");
    }

    @Test
    @DisplayName("getFile() should return the value set via setFile()")
    void getFileReturnsSetValue() {
        // Given
        String expectedFile = "config/logback.xml";
        includeModel.setFile(expectedFile);
        // When
        String actualFile = includeModel.getFile();
        // Then
        assertEquals(expectedFile, actualFile, "getFile() should return the same value that was set with setFile()");
    }

    /**
     * Parameterized test that iterates over a comprehensive set of scenarios
     * described in the JSON test case specification.
     *
     * @param initialFile        value passed to {@code setFile()} (may be {@code null})
     * @param expected           the expected result from {@code getFile()}
     * @param resetAfterPrevious if {@code true}, a non‑null value is set first
     *                           and then {@code setFile(initialFile)} is called to
     *                           simulate resetting the property to {@code null}
     * @param description        human‑readable description used in the assertion message
     */
    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("fileProvider")
    @DisplayName("getFile() returns the exact string that was set (including edge‑cases)")
    void getFileVariousScenarios(String initialFile, String expected, boolean resetAfterPrevious, String description) {
        // Arrange
        if (resetAfterPrevious) {
            // Simulate a previous non‑null assignment before resetting to the test value
            includeModel.setFile("temporaryValue");
            // initialFile will be null in this scenario
            includeModel.setFile(initialFile);
        } else if (initialFile != null) {
            includeModel.setFile(initialFile);
        }
        // else: leave the model untouched to keep the default null
        // Act
        String actual = includeModel.getFile();
        // Assert
        assertEquals(expected, actual, description);
    }
}
