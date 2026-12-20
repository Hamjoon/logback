package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ModelHandler;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the protected {@code addModelHandlerAssociations} method of
 * {@link GenericXMLConfigurator}. The method is exercised via a
 * subclass that exposes it as {@code publicAddModelHandlerAssociations}.
 * A Mockito mock of {@link DefaultProcessor} is used to verify that the
 * configurator registers at least one model‑handler association.
 */
public class GenericXMLConfigurator_addModelHandlerAssociations_17_SBTest {

    /**
     * Subclass that makes the protected method accessible for testing
     * and provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by
     * {@link GenericXMLConfigurator}.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test.
        }

        void publicAddModelHandlerAssociations(DefaultProcessor processor) {
            super.addModelHandlerAssociations(processor);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testAddModelHandlerAssociations() {
        // Arrange: create the configurator and a mock processor
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);

        // Act: invoke the method under test
        configurator.publicAddModelHandlerAssociations(mockProcessor);

        // Assert: verify that the processor received at least one handler registration
        Mockito.verify(mockProcessor, Mockito.atLeastOnce())
                .addModelHandler(Mockito.any(Class.class), Mockito.any(ModelHandler.class));
    }
}
