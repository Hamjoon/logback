package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link GenericXMLConfigurator}.
 * The default implementation is a no‑op, therefore the test verifies that no status
 * entries are added to the {@link StatusManager} when the method is invoked.
 */
public class GenericXMLConfigurator_sanityCheck_17_SBDTest {

    /**
     * Subclass exposing the protected {@code sanityCheck} method for testing.
     * The abstract {@code setImplicitRuleSupplier} method is implemented with a no‑op
     * because it is not needed for this test.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op implementation for testing purposes
        }

        void callSanityCheck(Model model) {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Mock the Logback Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the testable configurator and inject the mocked context
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(mockContext);

        // Mock a Model instance – the concrete content is irrelevant for the default implementation
        Model mockModel = Mockito.mock(Model.class);
        // No need to stub any methods on the model; the default sanityCheck does not use it.

        // Invoke the method under test
        configurator.callSanityCheck(mockModel);

        // Verify that the default implementation does not add any status entries
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));
    }
}
