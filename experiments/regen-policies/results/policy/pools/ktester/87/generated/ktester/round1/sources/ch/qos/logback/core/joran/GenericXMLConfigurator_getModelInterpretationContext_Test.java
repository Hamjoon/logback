package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_getModelInterpretationContext_Test {

    private TestConfigurator configurator;

    /**
     * Concrete subclass used only for testing the abstract {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
    }

    /**
     * Supplies a stream of different {@link ModelInterpretationContext} values.
     * The first element is {@code null} (default state), followed by two distinct mocks.
     */
    private static Stream<ModelInterpretationContext> modelInterpretationContextProvider() {
        ModelInterpretationContext mock1 = mock(ModelInterpretationContext.class);
        ModelInterpretationContext mock2 = mock(ModelInterpretationContext.class);
        return Stream.of(null, mock1, mock2);
    }

    @Test
    void getModelInterpretationContext_ShouldReturnNull_WhenNotInitialized() {
        // GIVEN – a freshly created configurator (modelInterpretationContext is null)
        // WHEN
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // THEN
        assertNull(result, "ModelInterpretationContext should be null before being set");
    }

    @Test
    void getModelInterpretationContext_ShouldReturnSameInstance_AsSetEarlier() {
        // GIVEN
        ModelInterpretationContext mockContext = mock(ModelInterpretationContext.class);
        // protected field accessible in same package
        configurator.modelInterpretationContext = mockContext;
        // WHEN
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // THEN
        assertSame(mockContext, result, "getModelInterpretationContext should return the instance that was set on the configurator");
    }

    /**
     * Explicit initialisation – after we set the protected field to a mock instance,
     * the getter must return the very same object.
     */
    @Test
    void getModelInterpretationContext_ShouldReturnSameInstance_AfterExplicitInitialisation() {
        // GIVEN
        ModelInterpretationContext mockContext = mock(ModelInterpretationContext.class);
        // direct field access (protected)
        configurator.modelInterpretationContext = mockContext;
        // WHEN
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // THEN
        assertSame(mockContext, result, "The getter should return the exact instance that was assigned to the field");
    }

    /**
     * Re‑assignment scenario – the field is mutable; after overwriting it with a second
     * instance, the getter must reflect the latest value.
     */
    @Test
    void getModelInterpretationContext_ShouldReflectLatestAssignment_WhenReassigned() {
        // GIVEN – first assignment
        ModelInterpretationContext first = mock(ModelInterpretationContext.class);
        configurator.modelInterpretationContext = first;
        // AND – second assignment
        ModelInterpretationContext second = mock(ModelInterpretationContext.class);
        configurator.modelInterpretationContext = second;
        // WHEN
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // THEN
        assertSame(second, result, "After re‑assigning, the getter must return the most recently set instance");
    }

    /**
     * Parameterised version that runs the same assertion for a variety of
     * pre‑configured values (null, mock, real instance). Demonstrates that the
     * getter consistently returns whatever is stored in the field.
     */
    @ParameterizedTest(name = "modelInterpretationContext = {0}")
    @MethodSource("modelInterpretationContextProvider")
    void getModelInterpretationContext_ShouldReturnFieldValue_Parameterized(ModelInterpretationContext expected) {
        // GIVEN
        configurator.modelInterpretationContext = expected;
        // WHEN
        ModelInterpretationContext actual = configurator.getModelInterpretationContext();
        // THEN
        assertSame(expected, actual, "Getter must return the exact value that is stored in the field");
    }
}
