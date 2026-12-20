package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class IncludeModel_getResource_Test {

    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        includeModel = null;
    }

    /**
     * Supplies the arguments for {@link #getResourceParameterized}.
     *
     * @return a stream of arguments matching the signature of the parameterized test.
     */
    private static Stream<Arguments> resourceProvider() {
        return Stream.of(// 1. Empty string case
        Arguments.of("Empty string: setResource(\"\") should return empty string", // resource
        "", // file
        null, // url
        null, // optional
        null, // expected
        ""), // 2. Explicit null via setter
        Arguments.of("Explicit null: setResource(null) should return null", // resource
        null, null, null, null, // expected
        null), // 3. Resource set together with other properties – they must not affect the result
        Arguments.of("Other properties do not interfere: resource='file:/tmp/config.xml' with file, url, optional set", // resource
        "file:/tmp/config.xml", // file
        "someFile.xml", // url
        "http://example.com/config", // optional
        "true", // expected
        "file:/tmp/config.xml"));
    }

    @Test
    @DisplayName("getResource() should return null when resource is not set")
    void getResourceReturnsNullByDefault() {
        // Given: a newly constructed IncludeModel (resource not set)
        // When:
        String result = includeModel.getResource();
        // Then:
        assertNull(result, "Expected resource to be null when not initialized");
    }

    @Test
    @DisplayName("getResource() should return the value set via setResource()")
    void getResourceReturnsSetValue() {
        // Given:
        String expectedResource = "classpath:/my-config.xml";
        includeModel.setResource(expectedResource);
        // When:
        String actualResource = includeModel.getResource();
        // Then:
        assertEquals(expectedResource, actualResource, "getResource() should return the value previously set with setResource()");
    }

    /**
     * Parameterized test covering the remaining scenarios:
     * <ul>
     *   <li>empty string</li>
     *   <li>explicit null</li>
     *   <li>resource together with other properties (file, url, optional)</li>
     * </ul>
     *
     * @param description   textual description of the scenario (used only for readability)
     * @param resourceValue value passed to {@code setResource()} (may be {@code null})
     * @param fileValue     value passed to {@code setFile()} (may be {@code null})
     * @param urlValue      value passed to {@code setUrl()} (may be {@code null})
     * @param optionalValue value passed to {@code setOptional()} (may be {@code null})
     * @param expected      the expected return value of {@code getResource()}
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("resourceProvider")
    @DisplayName("Parameterized tests for getResource() with various inputs")
    void getResourceParameterized(String description, String resourceValue, String fileValue, String urlValue, String optionalValue, String expected) {
        // Arrange: set the fields according to the parameters
        includeModel.setResource(resourceValue);
        if (fileValue != null) {
            includeModel.setFile(fileValue);
        }
        if (urlValue != null) {
            includeModel.setUrl(urlValue);
        }
        if (optionalValue != null) {
            includeModel.setOptional(optionalValue);
        }
        // Act:
        String actual = includeModel.getResource();
        // Assert:
        assertEquals(expected, actual, () -> "Unexpected result for scenario: " + description);
    }
}
