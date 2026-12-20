package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_26_STest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a minimal Context implementation (mock)
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add a substitution property
        String key = "myKey";
        String value = "myValue";
        mic.addSubstitutionProperty(key, value);

        // Assert: the property can be retrieved via the public API
        assertEquals("The value retrieved from the context must match the one that was added",
                value, mic.getSubstitutionProperty(key));
    }
}
