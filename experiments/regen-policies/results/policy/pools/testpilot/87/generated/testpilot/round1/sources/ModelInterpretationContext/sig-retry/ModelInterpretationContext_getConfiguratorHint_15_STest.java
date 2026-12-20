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
        // Arrange: create a mock Context (the only required constructor argument)
        Context mockContext = Mockito.mock(Context.class);

        // Create the context under test using the appropriate constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Verify the default state (no hint set yet)
        assertNull("Configurator hint should be null before being set", mic.getConfiguratorHint());

        // Act: set a hint and retrieve it
        Object expectedHint = new Object();
        mic.setConfiguratorHint(expectedHint);
        Object actualHint = mic.getConfiguratorHint();

        // Assert: the retrieved hint matches the one we set
        assertSame("Configurator hint returned should be the same instance that was set",
                expectedHint, actualHint);
    }
}
