package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_17_SBDTest {

    /**
     * A thin wrapper that makes the protected {@code sanityCheck(Model)} method
     * publicly accessible for testing.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        void invokeSanityCheck(Model model) {
            // call the protected method defined in GenericXMLConfigurator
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
        // The status list should be empty (no INFO, WARN or ERROR entries)
        assertTrue("No status messages should be recorded", statusManager.getCopyOfStatusList().isEmpty());

        // Additionally, verify that the highest level reported is NONE (i.e. no errors)
        // StatusUtil returns Status.OK (0) when there are no messages; we check for that.
        int highestLevel = ch.qos.logback.core.status.StatusUtil.getHighestLevel(configurator.getContext());
        assertEquals("Highest status level should be OK (no messages)", Status.OK, highestLevel);
    }
}
