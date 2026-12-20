package ch.qos.logback.core.property;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ResourceExistsPropertyDefiner_setResource_Test {

    /**
     * Instance of the class under test.
     */
    private ResourceExistsPropertyDefiner definer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        definer = new ResourceExistsPropertyDefiner();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the garbage collector and
        // makes the intent clear.
        definer = null;
    }

    /**
     * Supplies the data for {@link #setResource_basicAssignment(String, String)}.
     */
    private static Stream<Arguments> basicAssignmentProvider() {
        return Stream.of(// typical non‑empty value
        Arguments.of("classpath:myfile.txt", "classpath:myfile.txt"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null));
    }

    /**
     * Supplies the data for {@link #setResource_whitespaceHandling(String, String)}.
     */
    private static Stream<Arguments> whitespaceHandlingProvider() {
        return Stream.of(// three space characters
        Arguments.of("   ", "   "), // tab followed by newline
        Arguments.of("\t\n", "\t\n"));
    }

    @Test
    void setResource_assignsGivenString() {
        // given
        String expected = "classpath:my/config.xml";
        // when
        definer.setResource(expected);
        // then
        assertEquals(expected, definer.getResource(), "The resource string set via setResource should be returned by getResource");
    }

    @Test
    void setResource_allowsNullValue() {
        // given
        String expected = null;
        // when
        definer.setResource(expected);
        // then
        assertNull(definer.getResource(), "When null is passed to setResource, getResource should return null");
    }

    @Test
    void setResource_allowsEmptyString() {
        // given
        String expected = "";
        // when
        definer.setResource(expected);
        // then
        assertEquals(expected, definer.getResource(), "An empty string should be stored and returned unchanged");
    }

    /**
     * Verifies that {@code setResource} stores a normal string, an empty
     * string and {@code null} correctly.
     *
     * @param resource the value passed to {@code setResource}
     * @param expected the value we expect {@code getResource()} to return
     */
    @ParameterizedTest(name = "[{index}] setResource({0}) → getResource() = {1}")
    @MethodSource("basicAssignmentProvider")
    void setResource_basicAssignment(String resource, String expected) {
        // when
        definer.setResource(resource);
        // then
        if (expected == null) {
            assertNull(definer.getResource(), "When null is passed to setResource, getResource should return null");
        } else {
            assertEquals(expected, definer.getResource(), "The resource string set via setResource should be returned unchanged");
        }
    }

    /**
     * Checks that whitespace‑only and control‑character strings are stored
     * without alteration.
     *
     * @param resource the whitespace string passed to {@code setResource}
     * @param expected the exact same string we expect back from {@code getResource()}
     */
    @ParameterizedTest(name = "[{index}] setResource(\"{0}\") → getResource() = \"{1}\"")
    @MethodSource("whitespaceHandlingProvider")
    void setResource_whitespaceHandling(String resource, String expected) {
        // when
        definer.setResource(resource);
        // then
        assertEquals(expected, definer.getResource(), "Whitespace and control characters should be preserved exactly");
    }
}
