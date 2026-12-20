package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_17_SDTest {

    /**
     * A thin wrapper that makes the protected {@code sanityCheck(Model)} method
     * accessible for testing.  The abstract {@code setImplicitRuleSupplier} method
     * is implemented as a no‑op because it is not needed for this test.
     */
    private static class TestableConfigurator extends GenericXMLConfigurator {
        @Override
        public void setImplicitRuleSupplier(SaxEventInterpreter supplier) {
            // No‑op – the test does not require any implicit rule handling.
        }

        void invokeSanityCheck(Model model) {
            // call the protected method from the superclass
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange – create a configurator with a fresh context
        TestableConfigurator configurator = new TestableConfigurator();
        configurator.setContext(new ContextBase());

        // a mock Model – the default implementation of sanityCheck does not inspect it
        Model mockModel = Mockito.mock(Model.class);

        // capture the status list before the call
        List<Status> before = configurator.getContext()
                                          .getStatusManager()
                                          .getCopyOfStatusList();
        assertTrue("pre‑condition: no status messages", before.isEmpty());

        // Act – invoke the protected sanityCheck method
        configurator.invokeSanityCheck(mockModel);

        // Assert – the default implementation must not add any status entries
        List<Status> after = configurator.getContext()
                                         .getStatusManager()
                                         .getCopyOfStatusList();
        assertTrue("sanityCheck should not produce any status messages", after.isEmpty());
    }
}
