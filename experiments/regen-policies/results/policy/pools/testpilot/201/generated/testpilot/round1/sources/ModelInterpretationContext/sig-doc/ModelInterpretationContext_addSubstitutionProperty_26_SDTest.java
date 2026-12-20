package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_26_SDTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a mock Context (required by the constructor) and a fresh MIC instance.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: add a substitution property.
        mic.addSubstitutionProperty("myKey", "firstValue");

        // Assert: the property can be retrieved via the PropertyContainer contract.
        assertEquals("firstValue", mic.getProperty("myKey"));

        // Act again: add the same key with a different value (should overwrite).
        mic.addSubstitutionProperty("myKey", "secondValue");

        // Assert: the new value replaces the old one.
        assertEquals("secondValue", mic.getProperty("myKey"));
    }
}
