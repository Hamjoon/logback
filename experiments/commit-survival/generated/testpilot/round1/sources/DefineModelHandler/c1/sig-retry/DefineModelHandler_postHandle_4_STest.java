package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange: create a DefineModel with a name/value pair
        DefineModel defineModel = new DefineModel();
        defineModel.setName("myProp");

        // The current version of DefineModel does not expose a public setValue method,
        // so we set the private 'value' field via reflection.
        Field valueField = DefineModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(defineModel, "myValue");

        // Mock the Context that will receive the property
        Context mockContext = Mockito.mock(Context.class);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // The handler under test – its constructor requires a Context instance
        DefineModelHandler handler = new DefineModelHandler(mockContext);

        // Act: invoke postHandle
        handler.postHandle(mic, defineModel);

        // Assert: verify that the property was stored in the Context
        Mockito.verify(mockContext).putProperty("myProp", "myValue");
        // No other interactions with the Context should have occurred
        Mockito.verifyNoMoreInteractions(mockContext);
    }
}
