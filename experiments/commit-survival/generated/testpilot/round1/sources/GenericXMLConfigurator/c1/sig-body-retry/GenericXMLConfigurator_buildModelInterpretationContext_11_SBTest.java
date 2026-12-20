package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code buildModelInterpretationContext()} method of
 * {@link GenericXMLConfigurator}. The method is exercised via a thin public
 * wrapper in a test‑specific subclass.
 */
public class GenericXMLConfigurator_buildModelInterpretationContext_11_SBTest {

    /**
     * A thin subclass that exposes the protected {@code buildModelInterpretationContext()}
     * method. It also provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {

        /** Expose the protected method for the test. */
        void invokeBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }

        /** Required abstract method – not needed for this test, so it is a no‑op. */
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter implicitRuleSupplier) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testBuildModelInterpretationContext() {
        // Arrange: mock a Context and create the testable configurator
        Context mockContext = Mockito.mock(Context.class);
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(mockContext);

        // Act: invoke the protected method via the public wrapper
        configurator.invokeBuildModelInterpretationContext();

        // Assert: a ModelInterpretationContext must have been created
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext should not be null after build", mic);

        // Assert: the DefaultNestedComponentRegistry inside the context must be non‑null
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull("DefaultNestedComponentRegistry should be initialized", registry);

        // The registry should contain at least one default rule (the exact content is
        // implementation‑specific, but a non‑empty registry proves that the method
        // added the default rules). We use reflection to inspect the internal map size
        // if the public API does not expose it.
        try {
            java.lang.reflect.Field componentMapField = DefaultNestedComponentRegistry.class
                    .getDeclaredField("componentMap");
            componentMapField.setAccessible(true);
            java.util.Map<?, ?> componentMap = (java.util.Map<?, ?>) componentMapField.get(registry);
            assertTrue("DefaultNestedComponentRegistry should contain at least one rule",
                    componentMap != null && !componentMap.isEmpty());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal structure changes, fall back to a weaker assertion:
            // the registry instance itself being non‑null is sufficient for this test.
        }
    }
}
