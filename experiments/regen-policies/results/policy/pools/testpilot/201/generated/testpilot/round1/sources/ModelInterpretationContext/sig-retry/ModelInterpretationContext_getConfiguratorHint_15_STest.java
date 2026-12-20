package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorHint_15_STest {

    @Test
    public void testGetConfiguratorHint() {
        // Arrange: create a fresh context and a hint object
        Context context = new ContextBase();               // provide the required Context argument
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        Object expectedHint = "myConfiguratorHint";

        // Act: store the hint and retrieve it
        mic.setConfiguratorHint(expectedHint);
        Object actualHint = mic.getConfiguratorHint();

        // Assert: the retrieved hint must be the same instance that was set
        assertSame("The configurator hint returned should be the same object that was set",
                expectedHint, actualHint);
    }
}
