package ch.qos.logback.core.filter;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import ch.qos.logback.core.spi.FilterReply;

class Filter_getName_Test {

    private Filter<String> filter;

    /**
     * A minimal concrete subclass of {@link Filter} used for testing.
     */
    private static class TestFilter extends Filter<String> {

        @Override
        public FilterReply decide(String event) {
            // No filtering logic needed for the getName() tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear.
        filter = null;
    }

    @Test
    @DisplayName("getName() returns null when name has not been set")
    void getNameReturnsNullByDefault() {
        // Given: a newly created filter (set up in @BeforeEach)
        // When
        String name = filter.getName();
        // Then
        assertNull(name, "Expected name to be null before it is set");
    }

    @Test
    @DisplayName("getName() returns the value set via setName(String)")
    void getNameReturnsSetValue() {
        // Given
        String expectedName = "myTestFilter";
        filter.setName(expectedName);
        // When
        String actualName = filter.getName();
        // Then
        assertEquals(expectedName, actualName, "getName() should return the name that was set via setName()");
    }

    @Test
    @DisplayName("setName(null) results in getName() returning null")
    void setNameToNullResultsInNull() {
        // Given
        filter.setName(null);
        // When
        String name = filter.getName();
        // Then
        assertNull(name, "Setting name to null should make getName() return null");
    }

    @ParameterizedTest(name = "setName({0}) → getName() returns same value")
    @ValueSource(strings = { "myTestFilter", "", "   whitespace   " })
    @NullSource
    @DisplayName("setName(...) followed by getName() returns the same value")
    void setNameThenGetNameReturnsSameValue(String inputName) {
        // Given
        filter.setName(inputName);
        // When
        String actualName = filter.getName();
        // Then
        assertEquals(inputName, actualName, "getName() should return the exact value that was set via setName()");
    }
}