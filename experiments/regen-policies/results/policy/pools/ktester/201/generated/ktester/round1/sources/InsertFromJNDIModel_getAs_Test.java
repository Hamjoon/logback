package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_getAs_Test {

    private InsertFromJNDIModel model;

    /**
     * Runs before each test method – creates a fresh instance of the class under test.
     */
    @BeforeEach
    void setupBeforeEach() {
        model = new InsertFromJNDIModel();
    }

    /**
     * Runs after each test method – clears the reference for GC friendliness.
     */
    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Supplies the diverse string values used by {@link #getAs_returnsExactStringSetBySetter(String)}.
     */
    private static Stream<Arguments> provideStringValuesForGetAs() {
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // single character
        Arguments.of("a"), // alphanumeric 62 chars
        Arguments.of("abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"), // special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':,./<>?"));
    }

    /**
     * Verify that the default value of {@code as} is {@code null}.
     */
    @Test
    void getAs_returnsNullWhenNotSet() {
        // Given – a freshly constructed model (handled in @BeforeEach)
        // When
        String result = model.getAs();
        // Then
        assertNull(result, "Expected getAs() to return null when the property has not been set");
    }

    /**
     * Verify that {@code getAs()} returns the value previously supplied via {@code setAs()}.
     */
    @Test
    void getAs_returnsValueSetBySetter() {
        // Given
        String expected = "myAsKey";
        model.setAs(expected);
        // When
        String actual = model.getAs();
        // Then
        assertEquals(expected, actual, "getAs() should return the value set by setAs()");
    }

    /**
     * Verify that setting {@code as} to {@code null} results in {@code getAs()} returning {@code null}.
     */
    @Test
    void getAs_returnsNullAfterSettingNull() {
        // Given
        model.setAs("temporary");
        // explicit null assignment
        model.setAs(null);
        // When
        String result = model.getAs();
        // Then
        assertNull(result, "getAs() should return null after setAs(null) is called");
    }

    /**
     * Parameterised test that covers:
     * <ul>
     *   <li>empty string</li>
     *   <li>whitespace only string</li>
     *   <li>single character</li>
     *   <li>typical alphanumeric string (length 62)</li>
     *   <li>string with many special characters</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setAs({0}) → getAs() = {0}")
    @MethodSource("provideStringValuesForGetAs")
    void getAs_returnsExactStringSetBySetter(String input) {
        // Given
        model.setAs(input);
        // When
        String actual = model.getAs();
        // Then
        assertEquals(input, actual, () -> "getAs() should return the exact string that was set via setAs()");
    }

    /**
     * Verify that setting other properties does not influence the {@code as} property.
     */
    @Test
    void getAs_isUnaffectedByOtherSetters_beforeAs() {
        // Given: other fields are set first
        model.setEnvEntryName("env");
        model.setScopeStr("scope");
        model.setAs("valueAfterOtherProps");
        // When
        String actual = model.getAs();
        // Then
        assertEquals("valueAfterOtherProps", actual, "getAs() should return the value set after other properties, proving independence");
    }

    /**
     * Verify that a later call to {@code setAs} overwrites a previous value even when
     * other setters are invoked in between.
     */
    @Test
    void getAs_reflectsLastSetAsValueRegardlessOfInterveningCalls() {
        // Given: sequence of operations
        model.setAs("first");
        model.setEnvEntryName("env");
        model.setScopeStr("scope");
        model.setAs("finalValue");
        // When
        String actual = model.getAs();
        // Then
        assertEquals("finalValue", actual, "The last setAs call should win, irrespective of other setter calls in between");
    }

    /**
     * Verify that calling {@code setAs} multiple times without any other operations
     * returns the most recent value.
     */
    @Test
    void getAs_returnsLastValueWhenSetMultipleTimes() {
        // Given
        model.setAs("firstValue");
        model.setAs("secondValue");
        // When
        String actual = model.getAs();
        // Then
        assertEquals("secondValue", actual, "getAs() should reflect the last value assigned via setAs()");
    }
}