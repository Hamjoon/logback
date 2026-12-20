package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DependencyDefinition_getDependee_Test {

    // -----------------------------------------------------------------------
    @Mock
    Model // injected by Mockito
    mockModel;

    DependencyDefinition dependencyDefinition;

    String expectedDependee;

    @BeforeEach
    void setupBeforeEach() {
        // The default construction used by the non‑parameterised tests.
        expectedDependee = "my-dependee";
        dependencyDefinition = new DependencyDefinition(mockModel, expectedDependee);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test – just nullify references
        // to help the garbage collector (optional).
        dependencyDefinition = null;
        expectedDependee = null;
    }

    /**
     * Provides a range of possible {@code dependee} values, including
     * <ul>
     *   <li>{@code null}</li>
     *   <li>empty string</li>
     *   <li>regular non‑empty string</li>
     *   <li>Unicode / special characters</li>
     *   <li>leading and trailing whitespace</li>
     * </ul>
     */
    static Stream<Arguments> provideDependeeValues() {
        return Stream.of(// default / never‑assigned case – represented by null
        Arguments.of((String) null), // explicitly set to empty string
        Arguments.of(""), // regular non‑empty value
        Arguments.of("serviceA"), // Unicode and special characters
        Arguments.of("dependency-with-special-çħå®ç††"), // leading / trailing spaces (should be preserved)
        Arguments.of("   leading and trailing spaces   "));
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("getDependee() should return the String passed to the constructor")
    void getDependee_returnsCorrectString() {
        // Given – set‑up performed in @BeforeEach
        // When
        String actualDependee = dependencyDefinition.getDependee();
        // Then
        assertEquals(expectedDependee, actualDependee, "The dependee returned by getDependee() must match the value supplied to the constructor");
    }

    @Test
    @DisplayName("getDependee() should return null when the constructor receives a null dependee")
    void getDependee_returnsNullWhenDependeeIsNull() {
        // Given
        DependencyDefinition ddWithNullDependee = new DependencyDefinition(mockModel, null);
        // When
        String actualDependee = ddWithNullDependee.getDependee();
        // Then
        assertNull(actualDependee, "When the dependee argument is null, getDependee() must return null");
    }

    @ParameterizedTest(name = "getDependee() returns [{0}]")
    @MethodSource("provideDependeeValues")
    @DisplayName("Parameterized test for various dependee values")
    void getDependee_returnsExpectedValue(String expected) {
        // -------------------------------------------------------------------
        // Arrange – create a DependencyDefinition instance with the supplied value.
        // If the expected value is null we still use the constructor (it accepts null)
        // because the class does not expose a no‑arg constructor in the visible API.
        // -------------------------------------------------------------------
        DependencyDefinition dd = new DependencyDefinition(mockModel, expected);
        // -------------------------------------------------------------------
        // Act – invoke the method under test.
        // -------------------------------------------------------------------
        String actual = dd.getDependee();
        // -------------------------------------------------------------------
        // Assert – the returned value must be exactly the one we supplied.
        // This also implicitly checks that no trimming or transformation occurs.
        // -------------------------------------------------------------------
        assertEquals(expected, actual, () -> "getDependee() should return the exact value that was stored; expected: <" + expected + ">, actual: <" + actual + ">");
    }
}
