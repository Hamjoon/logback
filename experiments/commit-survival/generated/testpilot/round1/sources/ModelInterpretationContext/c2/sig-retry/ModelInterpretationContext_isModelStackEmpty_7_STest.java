package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isModelStackEmpty_7_STest {

    @Test
    public void testIsModelStackEmpty() {
        // Arrange – create a ModelInterpretationContext with the only required collaborator mocked
        Context context = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Initially the model stack must be empty
        assertTrue("Model stack should be empty initially", mic.isModelStackEmpty());

        // Act – push a model onto the stack
        Model childModel = Mockito.mock(Model.class);
        mic.pushModel(childModel);

        // The stack is no longer empty
        assertFalse("Model stack should not be empty after a push", mic.isModelStackEmpty());

        // Act – pop the model back off
        mic.popModel();

        // The stack should be empty again
        assertTrue("Model stack should be empty after popping the only element", mic.isModelStackEmpty());
    }
}
