package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import org.hamcrest.Matchers;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;

public class GenericXMLConfigurator_processModel_16_STest {

    @Test
    public void testProcessModel() throws Exception {
        // Arrange: create a minimal context and configurator
        Context context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);
        configurator.setRuleStore(new SimpleRuleStore());

        // Build a very small model that mimics an empty <configuration/> element
        Model model = new Model();
        model.setName("configuration");

        // Act: process the model – this should complete without throwing
        configurator.processModel(model);

        // Assert: no error status should have been recorded in the context
        int highestLevel = StatusUtil.getHighestLevel(context);
        assertEquals("Expected no error status after processing a minimal model",
                ErrorCodes.NO_ERROR, highestLevel);
        // Additionally, verify that the highest level is exactly the NO_ERROR constant
        assertThat(highestLevel, Matchers.is(ErrorCodes.NO_ERROR));
    }
}
