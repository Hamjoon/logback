package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorHint_16_SBTest {

    @Test
    public void testSetConfiguratorHint() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert: set a non‑null hint and verify the private field is updated
        Object hint = new Object();
        mic.setConfiguratorHint(hint);

        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        Object storedHint = hintField.get(mic);
        assertSame("The configurator hint should be stored exactly as supplied", hint, storedHint);

        // Act & Assert: set a null hint and verify the field becomes null
        mic.setConfiguratorHint(null);
        assertNull("The configurator hint should be null after setting null", hintField.get(mic));
    }
}
