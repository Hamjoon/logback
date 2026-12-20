package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getConfiguratorHint()}.
 */
public class ModelInterpretationContext_getConfiguratorHint_15_STest {

    @Test
    public void testGetConfiguratorHint() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Assert the default value is null
        assertNull("Configurator hint should be null before being set", mic.getConfiguratorHint());

        // Act: set a configurator hint and retrieve it
        String expectedHint = "testHint";
        mic.setConfiguratorHint(expectedHint);
        Object actualHint = mic.getConfiguratorHint();

        // Assert: the retrieved hint matches the one that was set
        assertSame("Configurator hint should be the same object that was set", expectedHint, actualHint);
    }
}
