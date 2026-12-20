package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ResourceExistsPropertyDefiner_getResource_Test {

    private ResourceExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        definer = new ResourceExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests
        definer = null;
    }

    /**
     * Supplies the test data for {@link #getResource_ShouldReturnExpectedValue_WhenSetResource(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the value passed to
     *         {@code setResource()} and the second element is the expected result of {@code getResource()}.
     */
    private static Stream<Arguments> resourceProvider() {
        return Stream.of(// Explicitly set null – should stay null
        Arguments.of(null, null), // Empty string – should be returned unchanged
        Arguments.of("", ""), // Typical class‑path resource path
        Arguments.of("classpath:/my/config.xml", "classpath:/my/config.xml"), // String with leading and trailing spaces – no trimming performed
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   "));
    }

    @Test
    void getResource_ShouldReturnNull_WhenNotSet() {
        // given – a freshly created definer (handled in @BeforeEach)
        // when
        String result = definer.getResource();
        // then
        assertNull(result, "Expected getResource() to return null when no resource has been set");
    }

    @Test
    void getResource_ShouldReturnSameString_AsSetResource() {
        // given
        String expectedResource = "classpath:my/config.properties";
        definer.setResource(expectedResource);
        // when
        String actualResource = definer.getResource();
        // then
        assertEquals(expectedResource, actualResource, "getResource() should return the exact string that was set via setResource()");
    }

    /**
     * Parameterized test covering the remaining scenarios from the JSON test
     * specification:
     *
     * <ul>
     *   <li>Explicitly set {@code null}</li>
     *   <li>Set an empty string</li>
     *   <li>Set a typical non‑empty class‑path resource string</li>
     *   <li>Set a string that contains leading/trailing whitespace</li>
     * </ul>
     *
     * The expectation is that {@code getResource()} returns precisely the value
     * passed to {@code setResource()}, without any modification.
     */
    @ParameterizedTest(name = "[{index}] setResource({0}) → expected getResource() = {1}")
    @MethodSource("resourceProvider")
    void getResource_ShouldReturnExpectedValue_WhenSetResource(String resource, String expected) {
        // given – set the resource (null is allowed)
        definer.setResource(resource);
        // when
        String actual = definer.getResource();
        // then
        assertEquals(expected, actual, () -> "After setResource(" + (resource == null ? "null" : "\"" + resource + "\"") + "), getResource() should return " + (expected == null ? "null" : "\"" + expected + "\""));
    }
}
