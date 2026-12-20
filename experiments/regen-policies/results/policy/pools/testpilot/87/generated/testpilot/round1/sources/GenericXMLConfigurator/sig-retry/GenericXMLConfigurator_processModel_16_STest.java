package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.JoranConfigurator;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusUtil;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;

public class GenericXMLConfigurator_processModel_16_STest {

    @Test
    public void testProcessModel() throws Exception {
        // Arrange: create a minimal context and a concrete configurator
        Context context = new ContextBase();
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore(context));

        // Build a very small model that mimics an empty <configuration/> element
        Model model = new Model("configuration");

        // Act: process the model – this should complete without throwing
        configurator.processModel(model);

        // Assert: no error status should have been recorded in the context
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        assertEquals("Expected no error status after processing a minimal model", 0, highestLevel);
        // Additionally, verify that the highest level is exactly zero (no error)
        assertThat(highestLevel, Matchers.is(0));
    }
}
