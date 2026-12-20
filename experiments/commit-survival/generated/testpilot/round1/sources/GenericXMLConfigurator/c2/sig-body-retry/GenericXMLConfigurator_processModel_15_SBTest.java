package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * Test for {@link GenericXMLConfigurator#processModel(Model)}.
 */
public class GenericXMLConfigurator_processModel_15_SBTest {

    @Test
    public void testProcessModel() {
        // Arrange: a real ContextBase (no need for a mock – it behaves like a normal context)
        ContextBase context = new ContextBase();

        // The configurator under test – use a concrete subclass of GenericXMLConfigurator
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // Build a minimal Model that mimics an empty <configuration/> element
        Model model = new Model();
        // The root element name expected by Logback
        model.setElementName("configuration");

        // Act: invoke the method under test
        configurator.processModel(model);

        // Assert: no error status should have been recorded in the context
        boolean hasError = context.getStatusManager()
                                   .getCopyOfStatusList()
                                   .stream()
                                   .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertTrue("The configuration process should not generate any ERROR status", !hasError);
    }
}
