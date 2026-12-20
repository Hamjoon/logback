package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getTopModel_3_SBTest {

    @Test
    public void testGetTopModel() throws Exception {
        // Arrange: create a context and a mock top model
        Context context = new ContextBase();
        Model mockTopModel = Mockito.mock(Model.class);

        // Create the ModelInterpretationContext instance and inject the context
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(context);

        // Use reflection to set the private 'topModel' field
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);
        topModelField.set(mic, mockTopModel);

        // Act: retrieve the top model via the method under test
        Model retrievedModel = mic.getTopModel();

        // Assert: the retrieved model should be the same instance we injected
        assertSame("The retrieved top model should be the same instance that was set", mockTopModel, retrievedModel);
    }
}
