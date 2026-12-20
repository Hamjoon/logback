package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PropertyModel_getFile_Test {

    private PropertyModel propertyModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        propertyModel = new PropertyModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain.
        propertyModel = null;
    }

    /**
     * Provides a stream of arguments where each argument consists of:
     * <ul>
     *   <li>value to set via {@code setFile}</li>
     *   <li>expected result from {@code getFile}</li>
     *   <li>description used only for readability in the test method</li>
     * </ul>
     */
    private static Stream<Arguments> fileValuesProvider() {
        // 100 'a' characters
        String longString = "a".repeat(100);
        return Stream.of(Arguments.of(null, null, "Explicitly setting file to null"), Arguments.of("", "", "Empty string should be returned unchanged"), Arguments.of(longString, longString, "Long string (100 chars) must be preserved"), Arguments.of("配置文件", "配置文件", "Unicode characters must be preserved"), Arguments.of("   ", "   ", "Whitespace‑only string must be returned as‑is"), Arguments.of("path/to/file\n\t", "path/to/file\n\t", "String containing newline and tab should be intact"));
    }

    @Test
    @DisplayName("getFile() returns null when no file has been set")
    void getFile_ReturnsNull_ByDefault() {
        // Given: a newly created PropertyModel (no file set)
        // When
        String result = propertyModel.getFile();
        // Then
        assertNull(result, "Expected file to be null before any value is set");
    }

    @Test
    @DisplayName("getFile() returns the value previously set via setFile")
    void getFile_ReturnsValue_AfterSetFile() {
        // Given
        String expectedFile = "config/logback.xml";
        propertyModel.setFile(expectedFile);
        // When
        String actualFile = propertyModel.getFile();
        // Then
        assertEquals(expectedFile, actualFile, "getFile() should return the exact value supplied to setFile()");
    }

    @Test
    @DisplayName("getFile() reflects the most recent value after multiple setFile calls")
    void getFile_UpdatesWhenSetFileCalledMultipleTimes() {
        // Given
        propertyModel.setFile("first.xml");
        // When
        propertyModel.setFile("second.xml");
        String result = propertyModel.getFile();
        // Then
        assertEquals("second.xml", result, "getFile() should return the latest value assigned via setFile()");
    }

    @Test
    @DisplayName("getFile() is independent of other attributes (resource, scopeStr, value)")
    void getFile_IsIndependentOfOtherAttributes() {
        // Given
        propertyModel.setFile("only-file.xml");
        propertyModel.setResource("some-resource");
        propertyModel.setScopeStr("some-scope");
        propertyModel.setValue("some-value");
        // When
        String fileResult = propertyModel.getFile();
        // Then
        assertEquals("only-file.xml", fileResult, "Changing other attributes must not affect the file attribute");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("fileValuesProvider")
    @DisplayName("getFile() returns the exact value that was set via setFile")
    void getFile_ReturnsExactValue_ForVariousInputs(String input, String expected, String _description) {
        // Given
        propertyModel.setFile(input);
        // When
        String actual = propertyModel.getFile();
        // Then
        assertEquals(expected, actual, () -> "Expected getFile() to return the same value that was set via setFile()");
    }

    @Test
    @DisplayName("getFile() reflects the most recent value after multiple setFile calls (different values)")
    void getFile_ReflectsMostRecentAfterMultipleSets() {
        // Given
        propertyModel.setFile("first.txt");
        // When
        propertyModel.setFile("second.txt");
        String result = propertyModel.getFile();
        // Then
        assertEquals("second.txt", result, "After multiple setFile calls, getFile() must return the last assigned value");
    }

    @Test
    @DisplayName("getFile() remains unchanged when other attributes are modified after setting file")
    void getFile_UnchangedWhenOtherAttributesModified() {
        // Given
        propertyModel.setFile("config/app.properties");
        // When: modify other fields
        propertyModel.setValue("someValue");
        propertyModel.setResource("someResource");
        propertyModel.setScopeStr("someScope");
        // Then
        assertEquals("config/app.properties", propertyModel.getFile(), "Modifying other properties must not affect the stored file value");
    }
}
