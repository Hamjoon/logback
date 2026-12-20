package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_17_SBDTest {

    /**
     * A thin wrapper that makes the protected {@code sanityCheck(Model)} method
     * publicly accessible for testing and supplies a dummy implementation for the
     * abstract {@code setImplicitRuleSupplier} method.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No implicit rules are required for this sanity‑check test.
        }

        void invokeSanityCheck(Model model) {
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange – create a configurator with a fresh context and a simple model
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(new ContextBase());

        // The Model class in Logback is concrete; an empty instance is sufficient.
        Model emptyModel = new Model();

        // Act – invoke the sanity‑check routine
        configurator.invokeSanityCheck(emptyModel);

        // Assert – the default implementation must not add any status messages.
        StatusManager statusManager = configurator.getContext().getStatusManager();
        assertTrue("No status messages should be recorded",
                statusManager.getCopyOfStatusList().isEmpty());

        // Additionally, verify that the highest level reported is INFO (i.e. no errors)
        int highestLevel = StatusUtil.getHighestLevel(configurator.getContext().getStatusManager());
        assertEquals("Highest status level should be INFO (no messages)",
                Status.INFO, highestLevel);
    }
}
