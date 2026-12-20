package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class IncludeModel_setFile_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but clarifies intent.
        includeModel = null;
    }

    /**
     * Supplies test arguments for {@link #testSetFileVarious(String, String)}.
     *
     * Each {@link Arguments} entry mirrors one case from the JSON definition.
     */
    static Stream<Arguments> setFileProvider() {
        return Stream.of(// Typical non‑empty filename
        Arguments.of("config.xml", "config.xml"), // Empty string
        Arguments.of("", ""), // Null value
        Arguments.of(null, null), // Whitespace only
        Arguments.of("   ", "   "), // Very long filename
        Arguments.of("/path/to/very/long/file/name/that/exceeds/typical/limits/for/testing/purposes.txt", "/path/to/very/long/file/name/that/exceeds/typical/limits/for/testing/purposes.txt"), // Filename with spaces and special characters
        Arguments.of("file with spaces & symbols #$%", "file with spaces & symbols #$%"));
    }

    @Test
    @DisplayName("setFile should store the provided value and be retrievable via getFile")
    void testSetFileStoresValue() {
        // GIVEN
        String expectedFile = "config/include.xml";
        // WHEN
        includeModel.setFile(expectedFile);
        // THEN
        assertEquals(expectedFile, includeModel.getFile(), "The file value set via setFile should be returned by getFile");
    }

    @Test
    @DisplayName("setFile should allow null values")
    void testSetFileAcceptsNull() {
        // GIVEN
        String expectedFile = null;
        // WHEN
        includeModel.setFile(expectedFile);
        // THEN
        assertNull(includeModel.getFile(), "When null is passed to setFile, getFile should return null");
    }

    @Test
    @DisplayName("setFile should not affect other properties")
    void testSetFileDoesNotTouchOtherFields() {
        // GIVEN – initialise other properties with distinct values
        includeModel.setOptional("true");
        includeModel.setUrl("http://example.com");
        includeModel.setResource("classpath:resource.xml");
        String newFile = "newFile.xml";
        // WHEN – change only the file property
        includeModel.setFile(newFile);
        // THEN – verify file is updated while others stay unchanged
        assertEquals(newFile, includeModel.getFile(), "File should be updated");
        assertEquals("true", includeModel.getOptional(), "Optional should remain unchanged");
        assertEquals("http://example.com", includeModel.getUrl(), "Url should remain unchanged");
        assertEquals("classpath:resource.xml", includeModel.getResource(), "Resource should remain unchanged");
    }

    /**
     * Parameterized test that verifies {@link IncludeModel#setFile(String)} stores
     * the exact value that is passed, regardless of content (empty, whitespace,
     * long strings, special characters, or {@code null}).
     *
     * The test data originates from the supplied JSON test cases.
     */
    @ParameterizedTest(name = "[{index}] setFile(''{0}'') → expect getFile() = ''{1}''")
    @MethodSource("setFileProvider")
    @DisplayName("setFile should store the provided value and be retrievable via getFile")
    void testSetFileVarious(String inputFile, String expectedFile) {
        // WHEN
        includeModel.setFile(inputFile);
        // THEN
        assertEquals(expectedFile, includeModel.getFile(), () -> "Expected getFile() to return the value set via setFile()");
    }
}
