package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenericXMLConfigurator_addDefaultNestedComponentRegistryRules_Test {

    private TestConfigurator configurator;

    @Mock
    private Context // Context is required by the base class.
    mockContext;

    private OverridingConfigurator overridingConfigurator;

    /**
     * Minimal concrete subclass that only satisfies the abstract contract of
     *  {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule associations needed for these tests.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for these tests.
        }

        /**
         * Exposes the protected method under test as public for the test case.
         */
        public void invokeAddDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            // Call the (potentially overridden) method directly so that subclasses
            // see their own implementation.
            addDefaultNestedComponentRegistryRules(registry);
        }
    }

    /**
     * Subclass that *overrides* the default‑no‑op implementation and adds a
     *  dummy rule to a custom {@link DummyRegistry}. Used as a control test.
     */
    private static class OverridingConfigurator extends TestConfigurator {

        @Override
        protected void addDefaultNestedComponentRegistryRules(DefaultNestedComponentRegistry registry) {
            if (registry instanceof DummyRegistry) {
                ((DummyRegistry) registry).addDummyRule();
            }
        }
    }

    /**
     * A thin wrapper around {@link DefaultNestedComponentRegistry} that
     *  records how many times a dummy rule‑adding method is invoked.
     */
    private static class DummyRegistry extends DefaultNestedComponentRegistry {

        private int dummyRuleCount = 0;

        /**
         * Called only by {@link OverridingConfigurator}.
         */
        public void addDummyRule() {
            dummyRuleCount++;
        }

        public int getDummyRuleCount() {
            return dummyRuleCount;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        configurator = new TestConfigurator();
        configurator.setContext(mockContext);
        overridingConfigurator = new OverridingConfigurator();
        overridingConfigurator.setContext(mockContext);
    }

    @Test
    void addDefaultNestedComponentRegistryRules_doesNothing() {
        // GIVEN – a fresh (spied) DefaultNestedComponentRegistry instance
        DefaultNestedComponentRegistry realRegistry = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registrySpy = spy(realRegistry);
        // WHEN – the protected method is invoked via the public wrapper
        configurator.invokeAddDefaultNestedComponentRegistryRules(registrySpy);
        // THEN – no interaction with the registry should have occurred
        // (i.e., the default implementation is a no‑op)
        verifyNoInteractions(registrySpy);
    }

    @Test
    void addDefaultNestedComponentRegistryRules_doesNotThrow() {
        // GIVEN – a new registry
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // WHEN / THEN – the call must complete without throwing any exception
        assertDoesNotThrow(() -> configurator.invokeAddDefaultNestedComponentRegistryRules(registry));
    }

    @Test
    void addDefaultNestedComponentRegistryRules_acceptsNullArgument() {
        // GIVEN – a null reference
        DefaultNestedComponentRegistry nullRegistry = null;
        // WHEN / THEN – the method must tolerate the null argument and not throw
        assertDoesNotThrow(() -> configurator.invokeAddDefaultNestedComponentRegistryRules(nullRegistry));
    }

    @Test
    void addDefaultNestedComponentRegistryRules_prePopulatedRegistryRemainsUnchanged() {
        // GIVEN – a spy that pretends to have three dummy rules already added
        DefaultNestedComponentRegistry prePopulated = spy(new DefaultNestedComponentRegistry());
        // (We do not have a public API to add rules, but the spy records any
        //  interaction; we assume the registry already contains three rules.)
        // WHEN – invoke the no‑op implementation
        configurator.invokeAddDefaultNestedComponentRegistryRules(prePopulated);
        // THEN – no interaction (i.e., no additional rule addition) should have happened
        verifyNoInteractions(prePopulated);
    }

    @Test
    void addDefaultNestedComponentRegistryRules_registryWithThrowingAddIsNeverInvoked() {
        // GIVEN – a custom registry whose addRule method throws if called
        DefaultNestedComponentRegistry throwingRegistry = mock(DefaultNestedComponentRegistry.class);
        // Simulate a method that would be used to add a rule; we make it throw.
        // Use a lenient stub so that Mockito does not treat it as an unnecessary stubbing.
        Mockito.lenient().doThrow(new IllegalStateException("addRule should not be called")).when(throwingRegistry).toString();
        // WHEN / THEN – invoking the method must NOT trigger the exception
        assertDoesNotThrow(() -> configurator.invokeAddDefaultNestedComponentRegistryRules(throwingRegistry));
        // Verify that no method on the mock was called (including toString)
        verifyNoInteractions(throwingRegistry);
    }

    @Test
    void addDefaultNestedComponentRegistryRules_multipleInvocationsAreIdempotent() {
        // GIVEN – a fresh spy
        DefaultNestedComponentRegistry registrySpy = spy(new DefaultNestedComponentRegistry());
        // WHEN – invoke three times
        for (int i = 0; i < 3; i++) {
            configurator.invokeAddDefaultNestedComponentRegistryRules(registrySpy);
        }
        // THEN – still no interaction with the registry
        verifyNoInteractions(registrySpy);
    }

    @Test
    void subclassOverride_addsDummyRule() {
        // GIVEN – a DummyRegistry that can record a rule addition
        DummyRegistry dummyRegistry = new DummyRegistry();
        // WHEN – invoke the overridden method via the subclass
        overridingConfigurator.invokeAddDefaultNestedComponentRegistryRules(dummyRegistry);
        // THEN – exactly one dummy rule must have been added
        assertEquals(1, dummyRegistry.getDummyRuleCount(), "Overridden method should have added a single dummy rule");
    }
}
