package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorHint_15_SBTest {

    @Test
    public void testGetConfiguratorHint() throws Exception {
        // Create a real‑method mock so that the actual getConfiguratorHint() implementation is used
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class, Mockito.CALLS_REAL_METHODS);

        // By default the hint should be null
        assertNull("Configurator hint should be null before it is set", mic.getConfiguratorHint());

        // Prepare a dummy hint object
        Object expectedHint = "dummyHint";

        // Use reflection to inject the hint into the private field
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        hintField.set(mic, expectedHint);

        // Verify that the getter returns the same object that was injected
        assertSame("Configurator hint returned by getter should match the injected value",
                expectedHint, mic.getConfiguratorHint());
    }
}
