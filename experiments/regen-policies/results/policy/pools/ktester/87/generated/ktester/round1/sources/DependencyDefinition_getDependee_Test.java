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
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DependencyDefinition_getDependee_Test {

    // -------------------------------------------------------------------------
    private static final String DEPENDEE_VALUE = "someDependee";

    @Mock
    private Model // mocked Model used as the depender
    mockDepender;

    private DependencyDefinition dependencyDefinition;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        dependencyDefinition = new DependencyDefinition(mockDepender, DEPENDEE_VALUE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        dependencyDefinition = null;
    }

    /**
     * Supplies test data for {@link #testGetDependeeWithVariousConstructorValues}.
     *
     * @return a stream of arguments: (dependee value, description)
     */
    private static Stream<Arguments> provideDependeeValues() {
        return Stream.of(Arguments.of("", "empty string"), Arguments.of("serviceA", "non‑empty string"));
    }

    /**
     * Supplies test data for {@link #testGetDependeeWithReflection}.
     *
     * @return a stream of arguments: (reflected value, description)
     */
    private static Stream<Arguments> provideReflectedDependeeValues() {
        return Stream.of(Arguments.of(null, "default null (field never explicitly set)"), Arguments.of("", "empty string set via reflection"), Arguments.of("serviceA", "non‑empty string set via reflection"));
    }

    // -------------------------------------------------------------------------
    @Test
    @DisplayName("getDependee() should return the value supplied via constructor")
    void testGetDependeeReturnsConstructorValue() {
        // Given – the fixture is already prepared in @BeforeEach
        // When
        String actualDependee = dependencyDefinition.getDependee();
        // Then
        assertEquals(DEPENDEE_VALUE, actualDependee, "The getDependee() method must return the exact string passed to the constructor");
    }

    @Test
    @DisplayName("getDependee() should return null when constructed with a null dependee")
    void testGetDependeeReturnsNullWhenDependeeIsNull() {
        // Given
        DependencyDefinition ddWithNull = new DependencyDefinition(mockDepender, null);
        // When
        String actualDependee = ddWithNull.getDependee();
        // Then
        assertNull(actualDependee, "When the dependee is null in the constructor, getDependee() should return null");
    }

    /**
     * Parameterized test that validates the behaviour of {@code getDependee()}
     * for empty and non‑empty strings supplied via the constructor.
     *
     * @param inputValue the value passed to the constructor
     * @param description a short description of the scenario
     */
    @ParameterizedTest(name = "{index} ⇒ {1}")
    @MethodSource("provideDependeeValues")
    @DisplayName("getDependee() should return the exact string supplied via constructor")
    void testGetDependeeWithVariousConstructorValues(String inputValue, String description) {
        // Given
        DependencyDefinition dd = new DependencyDefinition(mockDepender, inputValue);
        // When
        String actual = dd.getDependee();
        // Then
        assertEquals(inputValue, actual, () -> "Expected getDependee() to return the constructor value: " + description);
    }

    /**
     * Demonstrates that {@code getDependee()} simply returns the current field
     * value even when the field is mutated via reflection after construction.
     *
     * <p>This test covers the "default null" case (field never explicitly set)
     * and also re‑uses the empty / non‑empty scenarios via reflection.</p>
     *
     * @param reflectedValue the value to set via reflection
     * @param description a short description of the scenario
     */
    @ParameterizedTest(name = "{index} ⇒ {1}")
    @MethodSource("provideReflectedDependeeValues")
    @DisplayName("getDependee() should reflect the value set via reflection")
    void testGetDependeeWithReflection(String reflectedValue, String description) throws Exception {
        // Given: construct the object with a placeholder (null) – the field will be overwritten.
        DependencyDefinition dd = new DependencyDefinition(mockDepender, null);
        // Use reflection to set the package‑private 'dependee' field.
        Field dependeeField = DependencyDefinition.class.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        dependeeField.set(dd, reflectedValue);
        // When
        String actual = dd.getDependee();
        // Then
        assertEquals(reflectedValue, actual, () -> "After reflection, getDependee() should return the reflected value: " + description);
    }
}
