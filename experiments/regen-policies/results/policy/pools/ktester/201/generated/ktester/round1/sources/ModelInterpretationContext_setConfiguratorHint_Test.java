package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setConfiguratorHint_Test {

    /**
     * Mocked {@link Context} required for constructing {@link ModelInterpretationContext}.
     */
    @Mock
    Context mockContext;

    /**
     * Instance under test, created fresh for each test method.
     */
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor under test needs a non‑null Context.
        // The mock provided by Mockito is sufficient – its behaviour is not exercised here.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple test.
        mic = null;
    }

    /**
     * Supplies a variety of hint objects for the basic assignment test.
     *
     * @return a stream of arguments where each argument is a single hint object
     */
    static Stream<Arguments> basicHintProvider() {
        return Stream.of(// null hint
        Arguments.of((Object) null), // Integer wrapper
        Arguments.of(Integer.valueOf(42)), // String instance
        Arguments.of("simpleString"), // Mutable collection (ArrayList)
        Arguments.of(new ArrayList<>()));
    }

    /**
     * Provides Long, Double and Boolean wrapper instances.
     *
     * @return a stream of wrapper objects
     */
    static Stream<Arguments> wrapperHintProvider() {
        return Stream.of(Arguments.of(Long.valueOf(1234567890123L)), Arguments.of(Double.valueOf(3.14159)), Arguments.of(Boolean.TRUE));
    }

    @Test
    @DisplayName("setConfiguratorHint stores a non‑null hint")
    void setConfiguratorHint_storesNonNullHint() {
        // GIVEN
        Object hint = new Object();
        // WHEN
        mic.setConfiguratorHint(hint);
        // THEN
        assertSame(hint, mic.getConfiguratorHint(), "The configurator hint returned by getConfiguratorHint() must be the same instance that was set");
    }

    @Test
    @DisplayName("setConfiguratorHint stores a null hint")
    void setConfiguratorHint_storesNullHint() {
        // GIVEN
        Object hint = null;
        // WHEN
        mic.setConfiguratorHint(hint);
        // THEN
        assertNull(mic.getConfiguratorHint(), "The configurator hint should be null after setting a null value");
    }

    @Test
    @DisplayName("setConfiguratorHint overwrites previous hint")
    void setConfiguratorHint_overwritesPreviousValue() {
        // GIVEN
        Object firstHint = "firstHint";
        Object secondHint = "secondHint";
        mic.setConfiguratorHint(firstHint);
        assertEquals(firstHint, mic.getConfiguratorHint(), "Initial hint must be stored correctly");
        // WHEN
        mic.setConfiguratorHint(secondHint);
        // THEN
        assertEquals(secondHint, mic.getConfiguratorHint(), "Subsequent call must replace the previously stored hint");
    }

    /**
     * Verifies that {@code setConfiguratorHint} stores the supplied value
     * (including {@code null}) and that {@code getConfiguratorHint} returns
     * the exact same reference.
     *
     * @param hint the object to be stored as the configurator hint
     */
    @ParameterizedTest(name = "[{index}] setConfiguratorHint stores and returns: {0}")
    @MethodSource("basicHintProvider")
    void setConfiguratorHint_basicAssignments(Object hint) {
        // WHEN
        mic.setConfiguratorHint(hint);
        // THEN
        assertSame(hint, mic.getConfiguratorHint(), "The configurator hint returned must be the same instance that was set");
    }

    /**
     * Ensures that primitive wrapper objects are stored unchanged.
     *
     * @param hint the wrapper instance to be stored
     */
    @ParameterizedTest(name = "[{index}] setConfiguratorHint stores wrapper: {0}")
    @MethodSource("wrapperHintProvider")
    void setConfiguratorHint_primitiveWrapperTypes(Object hint) {
        // WHEN
        mic.setConfiguratorHint(hint);
        // THEN
        assertSame(hint, mic.getConfiguratorHint(), "Wrapper hint must be returned unchanged");
    }
}
