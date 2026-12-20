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
class NamedModel_getName_Test {

    /**
     * Instance under test, created fresh for each test method.
     */
    private NamedModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a clean instance.
        model = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        model = null;
    }

    /**
     * Supplies test arguments for {@link #getName_reflectsSetName(String, String)}.
     *
     * @return a stream of {@link Arguments} where the first element is the
     *         argument passed to {@code setName} and the second element is the
     *         expected result from {@code getName}.
     */
    private static Stream<Arguments> provideNamesForSetAndGet() {
        return Stream.of(// Typical non‑empty name
        Arguments.of("Alice", "Alice"), // Empty string – should be returned unchanged
        Arguments.of("", ""), // Name containing a newline character
        Arguments.of("Bob\nSmith", "Bob\nSmith"), // Explicit null – getter should also return null
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getName() returns null when name has not been set")
    void getName_returnsNullWhenUnset() {
        // Given – a freshly constructed NamedModel (set up in @BeforeEach)
        // When
        String actual = model.getName();
        // Then
        assertNull(actual, "Expected getName() to return null when no name was set");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName()")
    void getName_returnsValueSetBySetter() {
        // Given
        String expectedName = "testModelName";
        model.setName(expectedName);
        // When
        String actual = model.getName();
        // Then
        assertEquals(expectedName, actual, "getName() should return the same value that was set by setName()");
    }

    /**
     * Parameterized test covering various inputs to {@link NamedModel#setName(String)}
     * and verifying that {@link NamedModel#getName()} returns the exact same value.
     *
     * <p>Cases include:
     * <ul>
     *   <li>Typical non‑empty string ("Alice")</li>
     *   <li>Empty string ("")</li>
     *   <li>String containing whitespace and newline characters ("Bob\nSmith")</li>
     *   <li>Explicit {@code null} value</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} ⇒ setName({0}) → getName() == {1}")
    @MethodSource("provideNamesForSetAndGet")
    @DisplayName("getName() reflects the value passed to setName()")
    void getName_reflectsSetName(String inputName, String expectedName) {
        // Given – set the name (input may be null)
        model.setName(inputName);
        // When
        String actual = model.getName();
        // Then
        assertEquals(expectedName, actual, () -> "After setName(" + String.valueOf(inputName) + "), getName() should return " + String.valueOf(expectedName));
    }
}
