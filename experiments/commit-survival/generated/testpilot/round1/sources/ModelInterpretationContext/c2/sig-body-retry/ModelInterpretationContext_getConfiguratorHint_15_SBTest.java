package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorHint_15_SBTest {

    @Test
    public void testGetConfiguratorHint() throws Exception {
        // Mock the only required constructor dependency
        Context mockContext = Mockito.mock(Context.class);

        // Create the instance under test using the available constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Prepare a hint object
        Object expectedHint = "myConfiguratorHint";

        // Set the private field via reflection
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        hintField.set(mic, expectedHint);

        // Verify that getConfiguratorHint returns the same object
        Object actualHint = mic.getConfiguratorHint();
        assertSame("The configurator hint returned should be the same instance that was set",
                expectedHint, actualHint);
    }
}
