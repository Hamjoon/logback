package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_sanityCheck_16_SBDTest {

    /**
     * Subclass that makes the protected {@code sanityCheck} method visible for testing.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        void callSanityCheck(Model model) {
            // invoke the protected method from the superclass
            super.sanityCheck(model);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange: create a configurator with a fresh context
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        ContextBase context = new ContextBase();
        configurator.setContext(context);

        // Use a mock Model – the default implementation should ignore it completely
        Model mockModel = Mockito.mock(Model.class);

        // Act: invoke the method under test
        configurator.callSanityCheck(mockModel);

        // Assert: no status messages (errors, warnings, info) should have been added to the context
        List<?> statusList = context.getStatusManager().getCopyOfStatusList();
        assertTrue("sanityCheck should not add any status entries", statusList.isEmpty());

        // Additionally verify that the configurator did not interact with the model
        Mockito.verifyNoInteractions(mockModel);
    }
}
