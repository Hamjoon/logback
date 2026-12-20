package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_getModelInterpretationContext_Test {

    private TestConfigurator configurator;

    @Mock
    private ModelInterpretationContext mockMic;

    /**
     * Concrete subclass used only for testing purposes.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        /**
         * No‑op implementations for the abstract methods – they are irrelevant for these tests.
         */
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // not needed for this test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // not needed for this test
        }

        /**
         * Helper to inject a {@link ModelInterpretationContext} into the protected field.
         */
        void injectModelInterpretationContext(ModelInterpretationContext mic) {
            this.modelInterpretationContext = mic;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        // Ensure a clean state before each test.
        configurator.injectModelInterpretationContext(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Mockito resets the mock automatically; just drop the configurator reference.
        configurator = null;
    }

    @Test
    @DisplayName("getModelInterpretationContext() returns the injected context")
    void shouldReturnInjectedModelInterpretationContext() {
        // GIVEN: a mock ModelInterpretationContext is injected into the configurator
        configurator.injectModelInterpretationContext(mockMic);
        // WHEN: the getter is invoked
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // THEN: the same instance that was injected is returned
        assertSame(mockMic, result, "The getter should return the exact ModelInterpretationContext that was set");
    }

    @Test
    @DisplayName("getModelInterpretationContext() returns null when no context is set")
    void shouldReturnNullWhenNoContextSet() {
        // GIVEN: a freshly created configurator with no ModelInterpretationContext injected (default is null)
        // WHEN: the getter is invoked
        ModelInterpretationContext result = configurator.getModelInterpretationContext();
        // THEN: the result should be null
        assertNull(result, "The getter should return null when no context has been assigned");
    }

    @Test
    @DisplayName("Repeated calls return the same ModelInterpretationContext instance")
    void shouldReturnSameInstanceOnRepeatedCalls() {
        // GIVEN: a mock ModelInterpretationContext is injected once
        configurator.injectModelInterpretationContext(mockMic);
        // WHEN: the getter is called multiple times
        ModelInterpretationContext firstCall = configurator.getModelInterpretationContext();
        ModelInterpretationContext secondCall = configurator.getModelInterpretationContext();
        // THEN: both calls return the identical (same) instance
        assertSame(mockMic, firstCall, "First call should return the injected mock instance");
        assertSame(mockMic, secondCall, "Second call should return the same instance as the first call");
        assertSame(firstCall, secondCall, "Both calls must return the exact same object, not a new one");
    }
}
