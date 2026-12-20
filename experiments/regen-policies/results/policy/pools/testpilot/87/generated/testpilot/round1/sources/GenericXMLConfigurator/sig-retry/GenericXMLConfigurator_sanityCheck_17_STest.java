package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code sanityCheck(Model)} method of {@link GenericXMLConfigurator}.
 * The method is exercised via a thin public wrapper defined in a test‑specific subclass.
 */
public class GenericXMLConfigurator_sanityCheck_17_STest {

    /**
     * Simple subclass that exposes the protected {@code sanityCheck} method for testing.
     * It also provides a no‑op implementation of the abstract {@code setImplicitRuleSupplier}
     * method required by {@link GenericXMLConfigurator}.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        void callSanityCheck(Model model) {
            // invoke the protected method from the superclass
            super.sanityCheck(model);
        }

        // -----------------------------------------------------------------
        // Required abstract method from GenericXMLConfigurator.
        // The real implementation is irrelevant for this test, so we
        // provide an empty body.
        // -----------------------------------------------------------------
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testSanityCheck() {
        // ------------------------------------------------------------
        // 1. Set up a configurator with a real ContextBase so that
        //    status messages (errors, warnings, etc.) are recorded.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        TestConfigurator configurator = new TestConfigurator();
        configurator.setContext(context);

        // ------------------------------------------------------------
        // 2. Invoke sanityCheck with a null model – the implementation
        //    is expected to report an error.
        // ------------------------------------------------------------
        configurator.callSanityCheck(null);

        List<Status> statusListAfterNull = context.getStatusManager().getCopyOfStatusList();
        assertFalse("An error status should have been added for a null model", statusListAfterNull.isEmpty());

        boolean containsError = statusListAfterNull.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("The recorded status should be an ERROR level", containsError);

        // ------------------------------------------------------------
        // 3. Clear the status manager to isolate the next check.
        // ------------------------------------------------------------
        context.getStatusManager().clear();

        // ------------------------------------------------------------
        // 4. Invoke sanityCheck with a non‑null (mock) model – no error
        //    should be reported.
        // ------------------------------------------------------------
        Model mockModel = Mockito.mock(Model.class);
        configurator.callSanityCheck(mockModel);

        List<Status> statusListAfterValid = context.getStatusManager().getCopyOfStatusList();
        assertTrue("No error status should be recorded for a valid (non‑null) model",
                statusListAfterValid.isEmpty());
    }
}
