package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ModelHandler;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

/**
 * Tests the protected {@code addModelHandlerAssociations} method of
 * {@link GenericXMLConfigurator}. The method is exercised via a
 * package‑private subclass that exposes it as a public method. The test
 * verifies that the method interacts with the supplied {@link DefaultProcessor}
 * by invoking {@code addHandler(...)} at least once.
 */
public class GenericXMLConfigurator_addModelHandlerAssociations_18_STest {

    /**
     * Subclass that makes the protected method visible for testing and provides
     * a no‑op implementation of the abstract {@code setImplicitRuleSupplier}
     * method required by {@link GenericXMLConfigurator}.
     */
    static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // No implicit rule supplier needed for this test.
        }

        void exposeAddModelHandlerAssociations(DefaultProcessor processor) {
            super.addModelHandlerAssociations(processor);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() {
        // Arrange: a mock DefaultProcessor to capture interactions.
        DefaultProcessor mockProcessor = Mockito.mock(DefaultProcessor.class);
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();

        // Act: invoke the method under test.
        configurator.exposeAddModelHandlerAssociations(mockProcessor);

        // Assert: the configurator must have called addHandler on the processor
        // at least once with non‑null arguments.
        Mockito.verify(mockProcessor, Mockito.atLeastOnce())
                .addHandler(Mockito.any(Class.class), Mockito.any(ModelHandler.class));

        // A trivial assertion to keep JUnit happy if the verification passes.
        assertTrue(true);
    }
}
