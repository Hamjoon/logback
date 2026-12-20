package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildModelInterpretationContext_12_SBTest {

    /**
     * Subclass that makes the protected {@code buildModelInterpretationContext()}
     * method and the {@code modelInterpretationContext} field visible for the test.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        // expose the protected method
        public void invokeBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }

        // expose the protected field via a getter
        public ModelInterpretationContext getModelInterpretationContext() {
            return this.modelInterpretationContext;
        }
    }

    @Test
    public void testBuildModelInterpretationContext() {
        // Arrange – create a mock Context and the testable configurator
        Context mockContext = Mockito.mock(Context.class);
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(mockContext);

        // Act – invoke the protected method
        configurator.invokeBuildModelInterpretationContext();

        // Assert – the ModelInterpretationContext must have been created
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext should not be null after buildModelInterpretationContext()", mic);

        // The DefaultNestedComponentRegistry should also be instantiated and attached
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull("DefaultNestedComponentRegistry should be non‑null", registry);

        // At least one default rule should have been added (the exact number is not important,
        // we only need to be sure that the registry is not empty)
        assertTrue("DefaultNestedComponentRegistry should contain at least one rule",
                registry.getComponentRegistry().size() > 0);
    }
}
