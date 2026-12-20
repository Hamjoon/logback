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

    @Mock
    private Context // Mocked Context required by GenericXMLConfigurator
    mockContext;

    // Instance under test
    private TestConfigurator configurator;

    /**
     * Concrete subclass of {@link GenericXMLConfigurator} used for testing.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {

        TestConfigurator(Context context) {
            setContext(context);
        }

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // No rule associations needed for this test.
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test.
        }

        @Override
        protected void addModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // Not required for this test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete configurator with the mocked Context.
        configurator = new TestConfigurator(mockContext);
    }

    @Test
    void addDefaultNestedComponentRegistryRules_ShouldDoNothing() {
        // GIVEN: a mock DefaultNestedComponentRegistry
        DefaultNestedComponentRegistry mockRegistry = mock(DefaultNestedComponentRegistry.class);
        // WHEN: the method under test is invoked
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(mockRegistry));
        // THEN: the registry should not have been interacted with
        verifyNoInteractions(mockRegistry);
    }

    @Test
    void addDefaultNestedComponentRegistryRules_WithRealRegistry_ShouldNotThrow() {
        // GIVEN: a real instance (no‑arg constructor) of DefaultNestedComponentRegistry
        DefaultNestedComponentRegistry realRegistry = new DefaultNestedComponentRegistry();
        // WHEN / THEN: invoking the method must not throw any exception
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(realRegistry));
    }

    /**
     * Verify that the default implementation does not interact with a mocked registry.
     */
    @Test
    void addDefaultNestedComponentRegistryRules_ShouldDoNothing_WithMock() {
        // GIVEN: a mock DefaultNestedComponentRegistry
        DefaultNestedComponentRegistry mockRegistry = mock(DefaultNestedComponentRegistry.class);
        // WHEN: the method under test is invoked
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(mockRegistry));
        // THEN: the registry should not have been interacted with at all
        verifyNoInteractions(mockRegistry);
    }

    /**
     * Verify that invoking the method with a real (concrete) registry instance does not throw.
     */
    @Test
    void addDefaultNestedComponentRegistryRules_ShouldDoNothing_WithRealInstance() {
        // GIVEN: a real instance of DefaultNestedComponentRegistry
        DefaultNestedComponentRegistry realRegistry = new DefaultNestedComponentRegistry();
        // WHEN / THEN: invoking the method must not throw any exception
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(realRegistry));
    }

    /**
     * Verify that passing {@code null} as the registry argument is safe.
     * The method should simply return without throwing a {@link NullPointerException}.
     */
    @Test
    void addDefaultNestedComponentRegistryRules_ShouldDoNothing_WithNullRegistry() {
        // WHEN / THEN: invoking the method with null must not throw
        assertDoesNotThrow(() -> configurator.addDefaultNestedComponentRegistryRules(null));
    }
}
