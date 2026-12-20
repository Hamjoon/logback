package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#setConfiguratorHint(Object)}.
 */
public class ModelInterpretationContext_setConfiguratorHint_16_SBTest {

    @Test
    public void testSetConfiguratorHint() throws Exception {
        // Arrange: create a fresh context instance with a valid Logback Context
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Use reflection to access the private field that stores the hint
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);

        // Act & Assert 1: set a non‑null hint and verify it is stored correctly
        String hint1 = "myHintObject";
        mic.setConfiguratorHint(hint1);
        Object storedHint1 = hintField.get(mic);
        assertSame("The stored hint should be the same instance that was set", hint1, storedHint1);

        // Act & Assert 2: set a null hint and verify the field becomes null
        mic.setConfiguratorHint(null);
        Object storedHint2 = hintField.get(mic);
        assertNull("The stored hint should be null after setting a null value", storedHint2);
    }
}
