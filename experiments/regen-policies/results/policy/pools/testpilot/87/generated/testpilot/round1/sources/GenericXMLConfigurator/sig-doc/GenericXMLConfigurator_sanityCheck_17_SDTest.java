package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_17_SDTest {

    /**
     * Subclass that makes the protected {@code sanityCheck} method visible for testing.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        void callSanityCheck(Model model) {
            // invoke the protected method from the superclass
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: a configurator with a fresh context and a dummy model
        ContextBase context = new ContextBase();
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(context);

        Model dummyModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        configurator.callSanityCheck(dummyModel);

        // Assert: the default implementation should not add any status messages
        assertTrue("No status messages should be recorded after sanityCheck",
                context.getStatusManager().getCopyOfStatusList().isEmpty());
    }
}
