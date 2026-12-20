package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getConfiguratorHint_15_SBTest {

    @Test
    public void testGetConfiguratorHint() throws Exception {
        // Arrange: create a ModelInterpretationContext with a simple Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Use reflection to set the private configuratorHint field to a known value
        String expectedHint = "my-configurator-hint";
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        hintField.set(mic, expectedHint);

        // Act: retrieve the hint via the public getter
        Object actualHint = mic.getConfiguratorHint();

        // Assert: the returned hint matches what we set
        assertEquals("Configurator hint should be returned unchanged", expectedHint, actualHint);
    }
}
