package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#addSubstitutionProperty(String, String)}.
 */
public class ModelInterpretationContext_addSubstitutionProperty_19_SDTest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a mock Context (the real Context is not needed for this test)
        Context mockContext = Mockito.mock(Context.class);

        // The class under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act & Assert: first insertion
        mic.addSubstitutionProperty("myKey", "firstValue");
        assertEquals("firstValue", mic.getProperty("myKey"));

        // Act & Assert: overwrite the same key with a new value
        mic.addSubstitutionProperty("myKey", "secondValue");
        assertEquals("secondValue", mic.getProperty("myKey"));
    }
}
