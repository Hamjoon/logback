package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorHint_16_STest {

    @Test
    public void testSetConfiguratorHint() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext instance with a valid Context.
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act & Assert: set a non‑null hint and verify the internal field is updated.
        String hint = "myConfiguratorHint";
        mic.setConfiguratorHint(hint);

        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        Object storedHint = hintField.get(mic);
        assertSame("Configurator hint should be stored exactly as supplied", hint, storedHint);

        // Act & Assert: set a null hint and verify the field becomes null.
        mic.setConfiguratorHint(null);
        Object clearedHint = hintField.get(mic);
        assertNull("Configurator hint should be cleared when null is supplied", clearedHint);
    }
}
