package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// retained from template, though not required here
@ExtendWith(MockitoExtension.class)
class IncludeModel_getFile_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        includeModel = null;
    }

    /**
     * Supplies the test data for {@link #getFile_variousScenarios}.
     *
     * Each {@link Arguments} entry corresponds to one JSON test case:
     * <ul>
     *   <li>description – human‑readable explanation (used as the test name).</li>
     *   <li>fileValue – value passed to {@code setFile(...)} (may be {@code null}).</li>
     *   <li>optionalValue – value for {@code setOptional(...)} (or {@code null} if not set).</li>
     *   <li>urlValue – value for {@code setUrl(...)} (or {@code null} if not set).</li>
     *   <li>resourceValue – value for {@code setResource(...)} (or {@code null} if not set).</li>
     *   <li>expected – the expected result of {@code getFile()}.</li>
     * </ul>
     */
    private static Stream<Arguments> provideGetFileCases() {
        return Stream.of(// 1. Default state – never called setFile()
        Arguments.of("When a newly instantiated IncludeModel has never had setFile called, getFile() should return null (default field value).", // fileValue (not set)
        null, // optional
        null, // url
        null, // resource
        null, // expected
        null), // 2. Normal file name
        Arguments.of("After setting a normal file name via setFile(\"config.xml\"), getFile() must return the same string.", "config.xml", null, null, null, "config.xml"), // 3. Empty string
        Arguments.of("Setting an empty string as the file path should be stored unchanged; getFile() returns an empty string.", "", null, null, null, ""), // 4. Special characters, spaces and backslashes
        Arguments.of("File names containing spaces, backslashes and special characters must be preserved exactly by getFile().", "C:\\temp\\my file @#$%.xml", null, null, null, "C:\\temp\\my file @#$%.xml"), // 5. Explicitly set to null
        Arguments.of("Explicitly setting the file field to null should result in getFile() returning null.", null, null, null, null, null), // 6. Other properties should not affect file
        Arguments.of("Modifying other IncludeModel properties (optional, url, resource) must not affect the file field; getFile() still returns the value set via setFile.", "a.txt", "true", "http://example.com", "someResource", "a.txt"));
    }

    @Test
    void getFile_returnsSetValue() {
        // given
        String expectedFile = "config.xml";
        includeModel.setFile(expectedFile);
        // when
        String actualFile = includeModel.getFile();
        // then
        assertEquals(expectedFile, actualFile, "getFile() should return the value that was set via setFile()");
    }

    @Test
    void getFile_returnsNullWhenNotSet() {
        // given: no file has been set on the model
        // when
        String actualFile = includeModel.getFile();
        // then
        assertNull(actualFile, "getFile() should return null when the file attribute has not been set");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test cases.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideGetFileCases")
    void getFile_variousScenarios(String description, String fileValue, String optionalValue, String urlValue, String resourceValue, String expected) {
        // ----------------------------------------------------
        // Arrange: set the fields according to the test case.
        // ----------------------------------------------------
        // Explicitly set the file field – even when the value is null we call setFile(null)
        // to mimic the "explicitly setting to null" case.
        includeModel.setFile(fileValue);
        // Set other properties only if a value is provided (they should not influence getFile()).
        if (optionalValue != null) {
            includeModel.setOptional(optionalValue);
        }
        if (urlValue != null) {
            includeModel.setUrl(urlValue);
        }
        if (resourceValue != null) {
            includeModel.setResource(resourceValue);
        }
        // ----------------------------------------------------
        // Act
        // ----------------------------------------------------
        String actual = includeModel.getFile();
        // ----------------------------------------------------
        // Assert
        // ----------------------------------------------------
        assertEquals(expected, actual, description);
    }
}