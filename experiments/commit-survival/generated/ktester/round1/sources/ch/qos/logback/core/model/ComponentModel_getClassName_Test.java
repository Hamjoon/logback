package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ComponentModel_getClassName_Test {

    private ComponentModel componentModel;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        componentModel = new ComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly necessary but keeps the pattern consistent.
        componentModel = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSimpleValues() {
        return Stream.of(// empty string
        org.junit.jupiter.params.provider.Arguments.of("", ""), // whitespace only
        org.junit.jupiter.params.provider.Arguments.of("   ", "   "), // special characters
        org.junit.jupiter.params.provider.Arguments.of("My$Component_123", "My$Component_123"), // unicode characters (Chinese + emojis)
        org.junit.jupiter.params.provider.Arguments.of("组件模型🚀✨", "组件模型🚀✨"));
    }

    @Test
    @DisplayName("getClassName returns null when className has not been set")
    void getClassName_returnsNullWhenUnset() {
        // Given: a newly created ComponentModel with no className set (default state)
        // When
        String result = componentModel.getClassName();
        // Then
        assertNull(result, "Expected getClassName() to return null when className is not set");
    }

    @Test
    @DisplayName("getClassName returns the value previously set via setClassName")
    void getClassName_returnsValueSetBySetter() {
        // Given
        String expectedClassName = "com.example.MyComponent";
        componentModel.setClassName(expectedClassName);
        // When
        String actualClassName = componentModel.getClassName();
        // Then
        assertEquals(expectedClassName, actualClassName, "getClassName() should return the value that was set by setClassName()");
    }

    @Test
    @DisplayName("getClassName returns the most recent value after multiple setClassName calls")
    void getClassName_returnsMostRecentValueAfterMultipleSets() {
        // Given
        componentModel.setClassName("first.Value");
        componentModel.setClassName("second.Value");
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals("second.Value", actual, "getClassName() should reflect the latest value assigned via setClassName()");
    }

    @ParameterizedTest(name = "{index} => set=''{0}'', expected=''{1}''")
    @MethodSource("provideSimpleValues")
    @DisplayName("getClassName returns the exact value set (including empty, whitespace, specials, unicode)")
    void getClassName_returnsExactValue(String toSet, String expected) {
        // Given
        componentModel.setClassName(toSet);
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals(expected, actual, () -> "Expected getClassName() to return the value set via setClassName()");
    }

    @Test
    @DisplayName("getClassName returns null after explicit setClassName(null)")
    void getClassName_returnsNullAfterExplicitNullAssignment() {
        // Given
        componentModel.setClassName(null);
        // When
        String actual = componentModel.getClassName();
        // Then
        assertNull(actual, "Expected getClassName() to return null after setClassName(null)");
    }

    @Test
    @DisplayName("getClassName correctly returns a very long string (10,000 chars)")
    void getClassName_returnsVeryLongString() {
        // Given: build a string of 10,000 'A' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('A');
        }
        String longString = sb.toString();
        componentModel.setClassName(longString);
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals(longString, actual, "The getter should return the exact long string that was set, without truncation");
        assertEquals(10_000, actual.length(), "The length of the returned string should be 10,000 characters");
    }

    @Test
    @DisplayName("getClassName returns the last value after several updates")
    void getClassName_returnsLastValueAfterMultipleUpdates() {
        // Given
        componentModel.setClassName("first");
        componentModel.setClassName("second");
        componentModel.setClassName("final.Value");
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals("final.Value", actual, "After multiple setClassName calls, the getter must return the most recent value");
    }

    @Test
    @DisplayName("getClassName returns the same value after setting it twice")
    void getClassName_returnsSameValueAfterRepeatedSet() {
        // Given
        componentModel.setClassName("RepeatValue");
        // same value again
        componentModel.setClassName("RepeatValue");
        // When
        String actual = componentModel.getClassName();
        // Then
        assertEquals("RepeatValue", actual, "Setting the same value twice should leave the getter returning that value unchanged");
    }

    @Test
    @DisplayName("className field is instance‑specific; changes on one do not affect another")
    void getClassName_instanceIsolation() {
        // Create two independent instances
        ComponentModel first = new ComponentModel();
        ComponentModel second = new ComponentModel();
        // First instance gets a value, second stays untouched
        first.setClassName("First");
        // Verify isolation
        assertNull(second.getClassName(), "Second instance should still have null className (no shared state)");
        assertEquals("First", first.getClassName(), "First instance should return the value it was given");
    }
}