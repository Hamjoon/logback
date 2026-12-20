package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedModel_getName_Test {

    private NamedModel namedModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        namedModel = new NamedModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the garbage collector and clarifies intent.
        namedModel = null;
    }

    /**
     * Provides a stream of arguments: the value to set via {@code setName}
     * and the expected result from {@code getName()}.
     */
    private static Stream<Arguments> provideNamesForGetName() {
        return Stream.of(// Normal non‑null string
        Arguments.of("SimpleName", "SimpleName"), // Empty string – should be returned unchanged
        Arguments.of("", ""), // Whitespace preservation
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   "), // Unicode / special characters
        Arguments.of("特殊字符!@#", "特殊字符!@#"), // Explicit null (handled separately but included for completeness)
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getName() returns null when name has not been set")
    void getName_ReturnsNull_IfNeverSet() {
        // Given: a newly created NamedModel (setup in @BeforeEach)
        // When
        String result = namedModel.getName();
        // Then
        assertNull(result, "Expected getName() to return null when no name has been assigned");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName(String)")
    void getName_ReturnsSetValue() {
        // Given
        String expectedName = "myModel";
        namedModel.setName(expectedName);
        // When
        String actualName = namedModel.getName();
        // Then
        assertEquals(expectedName, actualName, "getName() should return the exact value that was set with setName(String)");
    }

    @Test
    @DisplayName("getName() returns null after name is explicitly set to null")
    void getName_ReturnsNull_AfterExplicitNullSet() {
        // Given
        namedModel.setName(null);
        // When
        String result = namedModel.getName();
        // Then
        assertNull(result, "Expected getName() to return null after explicitly setting name to null");
    }

    @ParameterizedTest(name = "setName({0}) → getName() returns {1}")
    @MethodSource("provideNamesForGetName")
    @DisplayName("getName() returns exactly the value set via setName(String)")
    void getName_ReturnsExactValue(String valueToSet, String expected) {
        // Given
        namedModel.setName(valueToSet);
        // When
        String actual = namedModel.getName();
        // Then
        assertEquals(expected, actual, () -> "Expected getName() to return the same value that was set (" + valueToSet + ")");
    }

    @Test
    @DisplayName("getName() returns the same object reference that was set")
    void getName_ReturnsSameReference() {
        // Given a distinct String instance (not interned)
        String original = new String("ReferenceEquality");
        namedModel.setName(original);
        // When
        String result = namedModel.getName();
        // Then – verify reference equality, not just value equality
        assertSame(original, result, "getName() should return the exact same String instance that was passed to setName");
    }

    @Test
    @DisplayName("getName() reflects the most recent setName call")
    void getName_ReflectsMostRecentUpdate() {
        // First update
        namedModel.setName("First");
        // Second update overwrites the first
        namedModel.setName("Second");
        // When
        String actual = namedModel.getName();
        // Then
        assertEquals("Second", actual, "After successive setName calls, getName() should return the last value set");
    }

    @Test
    @DisplayName("getName() returns null after a non‑null value is cleared with setName(null)")
    void getName_NullAfterClear() {
        // Set a temporary non‑null name
        namedModel.setName("Temp");
        // Clear it
        namedModel.setName(null);
        // When
        String actual = namedModel.getName();
        // Then
        assertNull(actual, "Expected getName() to return null after setting name to null");
    }

    @Test
    @DisplayName("getName() returns empty string after resetting from a non‑empty value")
    void getName_EmptyAfterReset() {
        // Set a non‑empty value then reset to empty
        namedModel.setName("NonEmpty");
        namedModel.setName("");
        // When
        String actual = namedModel.getName();
        // Then
        assertEquals("", actual, "Expected getName() to return an empty string after resetting the name to \"\"");
    }

    @Test
    @DisplayName("getName() preserves a string consisting only of spaces")
    void getName_PreservesSpacesOnly() {
        // Set a string with three spaces
        namedModel.setName("   ");
        // When
        String actual = namedModel.getName();
        // Then
        assertEquals("   ", actual, "Whitespace‑only strings should be preserved exactly by getName()");
    }

    @Test
    @DisplayName("Calling getName() on a null NamedModel reference throws NullPointerException")
    void getName_OnNullReference_ThrowsNPE() {
        // Given a null reference
        NamedModel nullModel = null;
        // When/Then
        assertThrows(NullPointerException.class, () -> nullModel.getName(), "Invoking getName() on a null reference should throw NullPointerException");
    }
}