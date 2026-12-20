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
        // Arrange – create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        String key = "testKey";

        // Act – add a property for the first time
        String firstValue = "firstValue";
        mic.addSubstitutionProperty(key, firstValue);

        // Assert – the property is stored and can be retrieved
        assertEquals("The property should be stored after first addition", firstValue, mic.getProperty(key));

        // Act – add the same property again with a different value (overwrite)
        String secondValue = "secondValue";
        mic.addSubstitutionProperty(key, secondValue);

        // Assert – the new value overwrites the old one
        assertEquals("The property should be overwritten with the new value", secondValue, mic.getProperty(key));
    }
}
