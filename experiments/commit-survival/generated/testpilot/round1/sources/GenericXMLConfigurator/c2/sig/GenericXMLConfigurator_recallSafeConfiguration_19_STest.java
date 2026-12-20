package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_recallSafeConfiguration_19_STest {

    @Test
    public void testRecallSafeConfiguration() {
        // Arrange: create a configurator with a fresh context
        ContextBase context = new ContextBase();
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act: invoke the method under test
        Model model = configurator.recallSafeConfiguration();

        // Assert: a non‑null Model instance must be returned and it must be associated with the same context
        assertNotNull("recallSafeConfiguration should never return null", model);
        // The Model returned by recallSafeConfiguration should carry the same context that we set.
        // This is a simple sanity check – the actual Model implementation stores the context internally.
        assertEquals("The Model should retain the configurator's context", context, model.getContext());
    }
}
