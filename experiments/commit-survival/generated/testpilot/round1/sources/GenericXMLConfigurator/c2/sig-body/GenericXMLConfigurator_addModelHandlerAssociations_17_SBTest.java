package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultProcessor;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.ConfigurationModel;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;

/**
 * Tests the protected {@code addModelHandlerAssociations} method of
 * {@link GenericXMLConfigurator}. The test creates a concrete subclass that
 * exposes the method, invokes it with a {@link DefaultProcessor} and then
 * verifies that a known model‑handler association (for {@link ConfigurationModel})
 * has been registered.
 */
public class GenericXMLConfigurator_addModelHandlerAssociations_17_SBTest {

    /**
     * Concrete subclass that makes the protected method public for testing.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        public void exposeAddModelHandlerAssociations(DefaultProcessor defaultProcessor) {
            // call the protected method from the superclass
            super.addModelHandlerAssociations(defaultProcessor);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() {
        // --------------------------------------------------------------------
        // Arrange – create a mock Context and a DefaultProcessor instance.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        DefaultProcessor defaultProcessor = new DefaultProcessor(mockContext);

        // --------------------------------------------------------------------
        // Act – invoke the method under test via the testable subclass.
        // --------------------------------------------------------------------
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.exposeAddModelHandlerAssociations(defaultProcessor);

        // --------------------------------------------------------------------
        // Assert – the ModelInterpretationContext should now contain a handler
        // for ConfigurationModel (one of the standard model types).
        // --------------------------------------------------------------------
        ModelInterpretationContext mic = defaultProcessor.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext must not be null", mic);
        // The handler map is internal; the public API provides a lookup method.
        // If the lookup returns null the association was not added.
        assertNotNull(
                "Handler for ConfigurationModel should be registered after addModelHandlerAssociations",
                mic.getModelHandler(ConfigurationModel.class));
    }
}
