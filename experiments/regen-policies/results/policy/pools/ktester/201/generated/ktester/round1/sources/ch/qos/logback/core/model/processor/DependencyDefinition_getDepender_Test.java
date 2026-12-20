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
class DependencyDefinition_getDepender_Test {

    // -----------------------------------------------------------------------
    @Mock
    Model // injected by Mockito
    mockDepender;

    private static final String DEPENDEE = "someDependee";

    private DependencyDefinition dependencyDefinition;

    @BeforeEach
    void setupBeforeEach() {
        // The mockDepender field is already initialised by Mockito.
        // Build the object under test with the mock and a constant dependee.
        dependencyDefinition = new DependencyDefinition(mockDepender, DEPENDEE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        dependencyDefinition = null;
    }

    /**
     * Provides the two scenarios described in the JSON test cases:
     * <ul>
     *   <li>Internal {@code depender} is {@code null} → expect {@code null}.</li>
     *   <li>Internal {@code depender} is a mock {@link Model} → expect the same mock instance.</li>
     * </ul>
     */
    Stream<Arguments> dependerProvider() {
        return Stream.of(// case: default value (null)
        Arguments.of(null, null, "When the internal `depender` field is null, getDepender() should return null."), // case: non‑null mock
        Arguments.of(mockDepender, mockDepender, "When the internal `depender` field is a non‑null Model, getDepender() should return that exact instance."));
    }

    // -----------------------------------------------------------------------
    @Test
    @DisplayName("getDepender() should return the Model instance supplied to the constructor")
    void getDepender_returnsSuppliedModel() {
        // Given – the fixture is prepared in @BeforeEach
        // When
        Model result = dependencyDefinition.getDepender();
        // Then
        assertNotNull(result, "The returned Model should not be null");
        assertSame(mockDepender, result, "getDepender() must return the exact Model instance passed to the constructor");
    }

    @Test
    @DisplayName("getDepender() returns null when DependencyDefinition is constructed with a null Model")
    void getDepender_returnsNullWhenConstructorArgIsNull() {
        // Given
        DependencyDefinition ddWithNull = new DependencyDefinition(null, DEPENDEE);
        // When
        Model result = ddWithNull.getDepender();
        // Then
        assertNull(result, "When constructed with a null Model, getDepender() should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("dependerProvider")
    @DisplayName("Depender Retrieval Tests – parameterized")
    void getDepender_parameterized(Model constructorArg, Model expected, String description) {
        // Given a DependencyDefinition built with the supplied constructor argument
        DependencyDefinition dd = new DependencyDefinition(constructorArg, DEPENDEE);
        // When
        Model result = dd.getDepender();
        // Then
        assertSame(expected, result, description);
    }
}
