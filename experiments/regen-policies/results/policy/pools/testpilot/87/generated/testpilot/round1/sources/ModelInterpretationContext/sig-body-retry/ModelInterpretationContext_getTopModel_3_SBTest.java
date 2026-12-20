package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getTopModel_3_SBTest {

    @Test
    public void testGetTopModel() throws Exception {
        // Create a mock Context required by the ModelInterpretationContext constructor.
        Context mockContext = Mockito.mock(Context.class);

        // Instantiate the context – the top model should be null initially.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        assertNull("Top model should be null before any manipulation", mic.getTopModel());

        // Prepare a mock Model instance.
        Model mockModel = Mockito.mock(Model.class);

        // Use reflection to inject the mock into the private 'topModel' field.
        Field topModelField = ModelInterpretationContext.class.getDeclaredField("topModel");
        topModelField.setAccessible(true);
        topModelField.set(mic, mockModel);

        // Verify that getTopModel now returns the injected mock.
        Model returned = mic.getTopModel();
        assertSame("getTopModel should return the model that was set via reflection", mockModel, returned);
    }
}
