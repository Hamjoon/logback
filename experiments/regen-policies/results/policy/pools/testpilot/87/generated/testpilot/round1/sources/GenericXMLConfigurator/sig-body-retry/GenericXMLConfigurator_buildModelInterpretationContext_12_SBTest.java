package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code buildModelInterpretationContext()} method of
 * {@link GenericXMLConfigurator}. The method is exercised via a small
 * concrete subclass that exposes the functionality for the test.
 */
public class GenericXMLConfigurator_buildModelInterpretationContext_12_SBTest {

    /**
     * A thin wrapper that makes the protected method visible to the test
     * and provides accessors for the fields that the method initialises.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {

        /** expose the protected method */
        void callBuildModelInterpretationContext() {
            super.buildModelInterpretationContext();
        }

        /** expose the protected field – must be public to match the superclass */
        @Override
        public ModelInterpretationContext getModelInterpretationContext() {
            return this.modelInterpretationContext;
        }

        /** implement the newly‑added abstract method with a no‑op implementation */
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No implicit rule supplier needed for this test
        }
    }

    @Test
    public void testBuildModelInterpretationContext() {
        // Arrange – create a configurator and a concrete Context implementation
        ContextBase context = new ContextBase();
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(context);

        // Act – invoke the method under test
        configurator.callBuildModelInterpretationContext();

        // Assert – a ModelInterpretationContext must have been created
        ModelInterpretationContext mic = configurator.getModelInterpretationContext();
        assertNotNull("modelInterpretationContext should not be null after build", mic);

        // The ModelInterpretationContext must hold the same Context we supplied
        // (ModelInterpretationContext extends ContextAwareBase, so getContext() is available)
        assertSame("ModelInterpretationContext should contain the same Context",
                context, mic.getContext());

        // The default nested component registry must be initialised
        DefaultNestedComponentRegistry registry = mic.getDefaultNestedComponentRegistry();
        assertNotNull("DefaultNestedComponentRegistry should be initialised", registry);
    }
}
