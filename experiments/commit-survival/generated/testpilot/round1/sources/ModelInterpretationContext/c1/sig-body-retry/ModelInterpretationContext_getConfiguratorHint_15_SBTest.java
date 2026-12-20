package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorHint_15_SBTest {

    @Test
    public void testGetConfiguratorHint() {
        // Arrange – create a mock Context (the only required collaborator)
        Context context = Mockito.mock(Context.class);

        // Act – instantiate the class under test using the available constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Assert – the default configurator hint should be null
        assertNull("Configurator hint should be null before it is set", mic.getConfiguratorHint());

        // Arrange – set a known hint value
        String expectedHint = "testHint";

        // The class provides a setter for the hint (public void setConfiguratorHint(Object))
        mic.setConfiguratorHint(expectedHint);

        // Assert – the getter must return the value that was set
        assertEquals("Configurator hint should return the value that was set", expectedHint, mic.getConfiguratorHint());
    }
}
