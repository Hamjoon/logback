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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getConfiguratorHint_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    private ModelInterpretationContext mic;

    // a distinct hint object for assertions
    private final Object hint = new Object();

    /**
     * Simple dummy class used to verify that a custom object reference
     * is returned unchanged by {@code getConfiguratorHint()}.
     */
    private static class DummyHint {
        // No behaviour needed – the test only cares about object identity.
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default create a MIC with no hint (null)
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        mic = null;
    }

    private static Stream<Arguments> provideHintsForSetter() {
        return Stream.of(// Integer hint
        Arguments.of(Integer.valueOf(42)), // String hint
        Arguments.of("myHint"), // custom object hint
        Arguments.of(new DummyHint()));
    }

    @Test
    void getConfiguratorHint_returnsNullWhenNotSetInConstructor() {
        // When the MIC is created with the single‑arg constructor,
        // the configuratorHint field is initialised to null.
        assertNull(mic.getConfiguratorHint(), "Configurator hint should be null when not supplied in the constructor");
    }

    @Test
    void getConfiguratorHint_returnsHintProvidedInTwoArgConstructor() {
        // Arrange – create a MIC supplying an explicit hint
        ModelInterpretationContext micWithHint = new ModelInterpretationContext(mockContext, hint);
        // Act & Assert
        assertSame(hint, micWithHint.getConfiguratorHint(), "Configurator hint should be the same object that was passed to the constructor");
    }

    @Test
    void getConfiguratorHint_reflectsValueSetViaSetter() {
        // Act – set a hint after construction
        mic.setConfiguratorHint(hint);
        // Assert – getter must return the newly set value
        assertSame(hint, mic.getConfiguratorHint(), "Configurator hint should reflect the value set via setConfiguratorHint()");
    }

    @Test
    void copyConstructor_copiesConfiguratorHintFromOriginalInstance() {
        // Arrange – original instance with a hint
        ModelInterpretationContext original = new ModelInterpretationContext(mockContext, hint);
        // Act – create a copy using the copy‑constructor
        ModelInterpretationContext copy = new ModelInterpretationContext(original);
        // Assert – the hint must be identical to the original's hint
        assertSame(hint, copy.getConfiguratorHint(), "Copy constructor should duplicate the configurator hint from the original instance");
    }

    /**
     * Parameterized test that verifies the setter works for several
     * different hint types (Integer, String, custom object).
     */
    @ParameterizedTest(name = "[{index}] setConfiguratorHint({0})")
    @MethodSource("provideHintsForSetter")
    void getConfiguratorHint_returnsHintSetViaSetter(Object providedHint) {
        mic.setConfiguratorHint(providedHint);
        assertSame(providedHint, mic.getConfiguratorHint(), "Getter should return the exact object that was set");
    }

    @Test
    void getConfiguratorHint_lastSetValueWins() {
        // First set
        mic.setConfiguratorHint("first");
        // Overwrite with second value
        mic.setConfiguratorHint("second");
        assertEquals("second", mic.getConfiguratorHint(), "When the hint is set twice, the last value should overwrite the previous one");
    }

    @Test
    void getConfiguratorHint_canBeResetToNull() {
        // Set an initial hint
        mic.setConfiguratorHint("temp");
        // Reset to null
        mic.setConfiguratorHint(null);
        assertNull(mic.getConfiguratorHint(), "After resetting the hint to null, the getter should return null");
    }
}
