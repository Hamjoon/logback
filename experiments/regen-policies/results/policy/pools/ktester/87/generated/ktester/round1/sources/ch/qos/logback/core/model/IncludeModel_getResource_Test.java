package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IncludeModel_getResource_Test {

    // Instance of the class under test
    private IncludeModel includeModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh IncludeModel before each test
        includeModel = new IncludeModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        includeModel = null;
    }

    /**
     * Provides the various resource values required by the parameterized test.
     *
     * @return a stream of arguments where each argument is a single {@code String}
     *         representing the resource to set.
     */
    static Stream<Arguments> resourceProvider() {
        // 100 characters of 'a'
        String longString = "a".repeat(100);
        return Stream.of(// case: resource not set (already covered by a dedicated test)
        // case: explicit null via setter
        Arguments.of((String) null), // case: regular non‑empty string
        Arguments.of("myResource"), // case: empty string
        Arguments.of(""), // case: whitespace‑only string
        Arguments.of("   "), // case: long string (100 'a's)
        Arguments.of(longString));
    }

    @Test
    @DisplayName("getResource() should return null when no resource has been set")
    void getResource_returnsNullWhenUnset() {
        // given – includeModel is freshly instantiated (handled in @BeforeEach)
        // when
        String actual = includeModel.getResource();
        // then
        assertNull(actual, "Resource should be null if it has not been set");
    }

    @Test
    @DisplayName("getResource() should return the value set via setResource()")
    void getResource_returnsValueSetBySetter() {
        // given
        String expectedResource = "classpath:/my-config.xml";
        includeModel.setResource(expectedResource);
        // when
        String actualResource = includeModel.getResource();
        // then
        assertEquals(expectedResource, actualResource, "getResource() must return the value previously set by setResource()");
    }

    @ParameterizedTest(name = "[{index}] setResource({0}) → getResource() = {0}")
    @MethodSource("resourceProvider")
    @DisplayName("getResource() returns exactly the value passed to setResource()")
    void getResource_returnsExactValue(String inputResource) {
        // given
        includeModel.setResource(inputResource);
        // when
        String actual = includeModel.getResource();
        // then
        assertEquals(inputResource, actual, "getResource() should return the exact string that was set (including null/empty).");
    }

    @Test
    @DisplayName("Setting other properties does not affect the stored resource")
    void getResource_unchangedWhenOtherPropertiesModified() {
        // given
        String initialResource = "initialResource";
        includeModel.setResource(initialResource);
        // when – modify unrelated fields
        includeModel.setFile("someFile.xml");
        includeModel.setUrl("http://example.com");
        includeModel.setOptional("true");
        // then – resource must stay the same
        assertEquals(initialResource, includeModel.getResource(), "Changing file, url or optional must not alter the resource value.");
    }

    @Test
    @DisplayName("Multiple setResource calls – last value wins")
    void getResource_returnsLastSetValueAfterMultipleCalls() {
        // given
        includeModel.setResource("first");
        includeModel.setResource("second");
        includeModel.setResource("finalResource");
        // when
        String actual = includeModel.getResource();
        // then
        assertEquals("finalResource", actual, "After multiple setResource calls, getResource() should return the value from the last call.");
    }
}