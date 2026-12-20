package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildModelInterpretationContext_Test {

    /**
     * The mock {@link Context} supplied to the configurator.
     */
    @Mock
    Context mockContext;

    /**
     * Concrete configurator used in the tests.
     */
    private TestConfigurator configurator;

    /**
     * Holds the registry passed to {@code addDefaultNestedComponentRegistryRules}.
     */
    private DefaultNestedComponentRegistry capturedRegistry;

    /**
     * Counter that records how many times {@code addDefaultNestedComponentRegistryRules}
     *  has been invoked on the test configurator.
     */
    private int addDefaultRulesInvocationCount;

    /**
     * Simple concrete subclass that supplies the abstract members.
     *  It records the registry argument and increments a call counter.
     */
    private class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for the test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for the test
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // Record the argument and increase the invocation counter
            capturedRegistry = registry;
            addDefaultRulesInvocationCount++;
        }
    }

    /**
     * Configurator that deliberately throws from {@code addDefaultNestedComponentRegistryRules}
     *  to test exception handling.
     */
    private static class ThrowingConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            throw new IllegalStateException("forced failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh configurator for each test and inject the mocked Context.
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        // Reset the captured registry before each test.
        capturedRegistry = null;
    }

    @Test
    void buildModelInterpretationContext_initialisesModelInterpretationContext_andAddsDefaultRules() {
        // GIVEN: a configurator with a non‑null Context
        configurator.setContext(mockContext);
        // WHEN: the method under test is invoked
        configurator.buildModelInterpretationContext();
        // THEN: a ModelInterpretationContext instance must have been created
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull(mic, "ModelInterpretationContext should not be null after building it");
        // AND: the ModelInterpretationContext must have been constructed with the same Context
        assertSame(mockContext, mic.getContext(), "ModelInterpretationContext should hold the same Context that was set on the configurator");
        // AND: addDefaultNestedComponentRegistryRules must have been called exactly once with the registry
        assertEquals(1, addDefaultRulesInvocationCount, "addDefaultNestedComponentRegistryRules should be invoked once");
        DefaultNestedComponentRegistry expectedRegistry = mic.getDefaultNestedComponentRegistry();
        assertNotNull(expectedRegistry, "DefaultNestedComponentRegistry obtained from ModelInterpretationContext must not be null");
        assertSame(expectedRegistry, capturedRegistry, "The registry passed to addDefaultNestedComponentRegistryRules should be the one from ModelInterpretationContext");
    }

    /* --------------------------------------------------------------
     *  Null context – ensure no NullPointerException and rule call occurs.
     * -------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_nullContext_createsModelInterpretationContext_andCallsRules() {
        // GIVEN: configurator without a Context (do NOT call setContext)
        // WHEN: the method under test is invoked
        configurator.buildModelInterpretationContext();
        // THEN: a ModelInterpretationContext is still created
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull(mic, "ModelInterpretationContext should be non‑null even when configurator context is null");
        // AND: its internal Context reference must be null
        assertNull(mic.getContext(), "ModelInterpretationContext.getContext() should return null when configurator's context is null");
        // AND: the rule‑registration hook must have been called exactly once
        assertEquals(1, addDefaultRulesInvocationCount, "addDefaultNestedComponentRegistryRules should be invoked once even with a null Context");
        assertSame(mic.getDefaultNestedComponentRegistry(), capturedRegistry, "The registry passed to the hook must be the one from the newly created ModelInterpretationContext");
    }

    /* --------------------------------------------------------------
     *  Multiple invocations – each call should replace the previous MIC.
     * -------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_multipleInvocations_replacePreviousInstance_andInvokeRulesEachTime() {
        // GIVEN: configurator with a Context
        configurator.setContext(mockContext);
        // FIRST INVOCATION
        configurator.buildModelInterpretationContext();
        ModelInterpretationContext first = configurator.getModelInterpretationContext();
        assertNotNull(first, "First ModelInterpretationContext should be non‑null");
        assertEquals(1, addDefaultRulesInvocationCount, "After first call, rule‑registration hook should have been invoked once");
        // SECOND INVOCATION
        configurator.buildModelInterpretationContext();
        ModelInterpretationContext second = configurator.getModelInterpretationContext();
        assertNotNull(second, "Second ModelInterpretationContext should be non‑null");
        assertEquals(2, addDefaultRulesInvocationCount, "After second call, rule‑registration hook should have been invoked twice");
        // VERIFY that a new instance replaced the old one
        assertNotSame(first, second, "Second invocation should replace the previous ModelInterpretationContext with a new instance");
        // BOTH instances must hold the same injected Context
        assertSame(mockContext, first.getContext(), "First ModelInterpretationContext should contain the injected Context");
        assertSame(mockContext, second.getContext(), "Second ModelInterpretationContext should contain the injected Context");
    }

    /* --------------------------------------------------------------
     *  Exception from addDefaultNestedComponentRegistryRules – ensure propagation.
     * -------------------------------------------------------------- */
    @Test
    void buildModelInterpretationContext_addDefaultRulesThrowsException_propagatesAndLeavesMICCreated() {
        // GIVEN: a configurator that throws from the hook
        ThrowingConfigurator throwingConfigurator = new ThrowingConfigurator();
        throwingConfigurator.setContext(mockContext);
        // WHEN / THEN: the IllegalStateException is propagated
        IllegalStateException ex = assertThrows(IllegalStateException.class, throwingConfigurator::buildModelInterpretationContext, "Expected IllegalStateException from overridden addDefaultNestedComponentRegistryRules");
        assertEquals("forced failure", ex.getMessage(), "Exception message should match the forced failure text");
        // AND: the ModelInterpretationContext field must have been assigned before the exception
        ModelInterpretationContext mic = throwingConfigurator.getModelInterpretationContext();
        assertNotNull(mic, "ModelInterpretationContext should be non‑null even when the hook throws");
        // The MIC's context should be the injected one
        assertSame(mockContext, mic.getContext(), "ModelInterpretationContext should retain the injected Context despite the exception");
    }
}
