package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class ModelInterpretationContext_addSubstitutionProperty_26_SBTest {

    @Test
    public void testAddSubstitutionProperty() throws Exception {
        // Arrange: create a real ModelInterpretationContext instance
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Create a mock VariableSubstitutionsHelper
        VariableSubstitutionsHelper mockHelper = Mockito.mock(VariableSubstitutionsHelper.class);

        // Inject the mock into the private field 'variableSubstitutionsHelper' via reflection
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(mic, mockHelper);

        // Act: call the method under test
        String testKey = "testKey";
        String testValue = "testValue";
        mic.addSubstitutionProperty(testKey, testValue);

        // Assert: verify that the helper received the exact call
        verify(mockHelper, times(1)).addSubstitutionProperty(testKey, testValue);
        verifyNoMoreInteractions(mockHelper);
    }
}
