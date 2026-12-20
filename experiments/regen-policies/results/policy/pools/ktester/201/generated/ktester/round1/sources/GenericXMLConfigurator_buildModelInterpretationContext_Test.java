package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_buildModelInterpretationContext_Test {

    @Mock
    private Context mockContext;

    private TestConfigurator configurator;

    /**
     * Minimal concrete implementation of {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        /**
         * Flag set when {@link #addDefaultNestedComponentRegistryRules} is called.
         */
        boolean defaultRulesAdded = false;

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for this test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for this test
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // Record that the hook was executed
            defaultRulesAdded = true;
        }

        /**
         * Expose the protected method for the test.
         */
        void invokeBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }
    }

    /**
     * Base concrete implementation used by most tests.
     */
    private static class BaseTestConfigurator extends GenericXMLConfigurator {

        boolean defaultRulesAdded = false;

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No‑op for these tests
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No‑op for these tests
        }

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            defaultRulesAdded = true;
        }

        /**
         * Expose the protected method for the test.
         */
        void invokeBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }
    }

    /**
     * Subclass that counts how many times the hook is invoked.
     */
    private static class CountingConfigurator extends BaseTestConfigurator {

        int callCount = 0;

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            callCount++;
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    /**
     * Subclass that records the registry argument passed to the hook.
     */
    private static class RegistryCapturingConfigurator extends BaseTestConfigurator {

        DefaultNestedComponentRegistry capturedRegistry;

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            capturedRegistry = registry;
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    /**
     * Subclass that throws a RuntimeException from the hook.
     */
    private static class ThrowingConfigurator extends BaseTestConfigurator {

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Subclass that stores every registry received from successive invocations.
     */
    private static class MultiRegistryConfigurator extends BaseTestConfigurator {

        final List<DefaultNestedComponentRegistry> registries = new ArrayList<>();

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            registries.add(registry);
            super.addDefaultNestedComponentRegistryRules(registry);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the shared configurator used in the @BeforeEach hook.
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the configurator reference to help GC; not strictly necessary.
        configurator = null;
    }

    @Test
    void buildModelInterpretationContext_multipleCallsReplaceInstance() {
        CountingConfigurator cfg = new CountingConfigurator();
        cfg.setContext(mockContext);
        cfg.invokeBuildModelInterpretationContext();
        ModelInterpretationContext first = cfg.getModelInterpretationContext();
        assertNotNull(first, "First ModelInterpretationContext must be non‑null");
        assertEquals(1, cfg.callCount, "Hook should have been called once after first invocation");
        cfg.invokeBuildModelInterpretationContext();
        ModelInterpretationContext second = cfg.getModelInterpretationContext();
        assertNotNull(second, "Second ModelInterpretationContext must be non‑null");
        assertEquals(2, cfg.callCount, "Hook should have been called twice after second invocation");
        assertNotSame(first, second, "A new ModelInterpretationContext must be created on each call");
    }

    @Test
    void buildModelInterpretationContext_propagatesExceptionFromHook() {
        ThrowingConfigurator cfg = new ThrowingConfigurator();
        cfg.setContext(mockContext);
        RuntimeException thrown = assertThrows(RuntimeException.class, cfg::invokeBuildModelInterpretationContext, "Exception from addDefaultNestedComponentRegistryRules must propagate");
        assertEquals("boom", thrown.getMessage());
        // The field should have been assigned before the hook threw.
        assertNotNull(cfg.getModelInterpretationContext(), "modelInterpretationContext must be set even when the hook throws");
    }

    @Test
    void buildModelInterpretationContext_passesExactRegistryInstance() {
        RegistryCapturingConfigurator cfg = new RegistryCapturingConfigurator();
        cfg.setContext(mockContext);
        cfg.invokeBuildModelInterpretationContext();
        DefaultNestedComponentRegistry fromMic = cfg.getModelInterpretationContext().getDefaultNestedComponentRegistry();
        assertSame(fromMic, cfg.capturedRegistry, "The registry passed to addDefaultNestedComponentRegistryRules must be the same instance returned by ModelInterpretationContext");
    }

    @Test
    void buildModelInterpretationContext_createsDistinctRegistriesOnEachCall() {
        MultiRegistryConfigurator cfg = new MultiRegistryConfigurator();
        cfg.setContext(mockContext);
        // first call
        cfg.invokeBuildModelInterpretationContext();
        // second call
        cfg.invokeBuildModelInterpretationContext();
        assertEquals(2, cfg.registries.size(), "Two registries should have been recorded (one per invocation)");
        assertNotSame(cfg.registries.get(0), cfg.registries.get(1), "Each invocation must receive a fresh DefaultNestedComponentRegistry instance");
    }

    @Test
    void buildModelInterpretationContext_propagatesExceptionFromModelInterpretationContextConstructor() {
        // Mock a Context that throws when any method (e.g., getName) is called.
        Context faultyContext = mock(Context.class);
        when(faultyContext.getName()).thenThrow(new RuntimeException("bad context"));
        BaseTestConfigurator cfg = new BaseTestConfigurator();
        cfg.setContext(faultyContext);
        RuntimeException thrown = assertThrows(RuntimeException.class, cfg::invokeBuildModelInterpretationContext, "Exception from ModelInterpretationContext constructor must propagate");
        assertEquals("bad context", thrown.getMessage());
        // Because the constructor failed, the field should stay null.
        assertNull(cfg.getModelInterpretationContext(), "modelInterpretationContext must remain null when construction fails");
    }
}
