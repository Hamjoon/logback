package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperty_26_SBDTest {

    @Test
    public void testAddSubstitutionProperty() throws Exception {
        // Create a fresh ModelInterpretationContext instance.
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Replace the internal VariableSubstitutionsHelper with a Mockito mock.
        VariableSubstitutionsHelper mockHelper = Mockito.mock(VariableSubstitutionsHelper.class);
        java.lang.reflect.Field helperField = ModelInterpretationContext.class
                .getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(mic, mockHelper);

        // Call the method under test.
        String testKey = "testKey";
        String testValue = "testValue";
        mic.addSubstitutionProperty(testKey, testValue);

        // Verify that the call was delegated to the helper.
        Mockito.verify(mockHelper).addSubstitutionProperty(testKey, testValue);
    }
}
