package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_17_SDTest {

    /**
     * Subclass that makes the protected {@code sanityCheck} method visible for testing
     * and provides a concrete implementation of the abstract {@code setImplicitRuleSupplier}
     * method required by {@link GenericXMLConfigurator}.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {

        /** Expose the protected sanityCheck method for the test. */
        void callSanityCheck(Model model) {
            super.sanityCheck(model);
        }

        /** No‑op implementation – the test does not need any implicit rule supplier. */
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // intentionally left blank for testing purposes
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: a configurator with a fresh context and a dummy model
        ContextBase context = new ContextBase();
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(context);

        Model dummyModel = Mockito.mock(Model.class);
        // The default sanityCheck implementation checks the model's context;
        // returning null ensures the check passes without adding a status message.
        Mockito.when(dummyModel.getContext()).thenReturn(null);

        // Act: invoke the method under test
        configurator.callSanityCheck(dummyModel);

        // Assert: the default implementation should not add any status messages
        assertTrue("No status messages should be recorded after sanityCheck",
                context.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}
