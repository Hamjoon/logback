package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_27_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a Context (required by the constructor) and a ModelInterpretationContext
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // The property must be set on the ModelInterpretationContext itself,
        // because getProperty() looks at the interpretation‑context's own property map,
        // not directly at the underlying Context.
        mic.putProperty("existingKey", "expectedValue");

        // Act: query both an existing and a non‑existing key
        String found = mic.getProperty("existingKey");
        String missing = mic.getProperty("nonExistingKey");

        // Assert: the existing key returns the value, missing key returns null
        assertEquals("expectedValue", found);
        assertNull(missing);
    }
}
