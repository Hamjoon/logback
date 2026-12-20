package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_getProperty_27_SBTest {

    @Test
    public void testGetProperty() {
        // Arrange: create a Context and set a known property
        Context context = new ContextBase();
        context.putProperty("existingKey", "expectedValue");

        // Act: create the ModelInterpretationContext and query properties
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        String found = mic.getProperty("existingKey");
        String missing = mic.getProperty("nonExistingKey");

        // Assert: the existing key returns the value, missing key returns null
        assertEquals("expectedValue", found);
        assertNull(missing);
    }
}
