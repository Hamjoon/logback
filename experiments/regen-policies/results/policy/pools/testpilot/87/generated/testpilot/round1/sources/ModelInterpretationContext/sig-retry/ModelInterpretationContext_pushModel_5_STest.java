package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushModel_5_STest {

    @Test
    public void testPushModel() {
        // Arrange: create a (mock) Context required by the constructor and a mock Model
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        Model mockModel = Mockito.mock(Model.class);

        // Act: push the model onto the context
        mic.pushModel(mockModel);

        // Assert: the internal stack contains the model and the current model reference is updated
        try {
            // Access the private 'modelStack' field
            Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
            stackField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Model> modelStack = (List<Model>) stackField.get(mic);
            assertEquals("Model stack should contain exactly one element after pushModel", 1, modelStack.size());
            assertSame("The model on the stack should be the one that was pushed", mockModel, modelStack.get(0));

            // Access the private 'currentModel' field
            Field currentField = ModelInterpretationContext.class.getDeclaredField("currentModel");
            currentField.setAccessible(true);
            Model currentModel = (Model) currentField.get(mic);
            assertSame("Current model should be updated to the pushed model", mockModel, currentModel);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on ModelInterpretationContext failed: " + e);
        }
    }
}
