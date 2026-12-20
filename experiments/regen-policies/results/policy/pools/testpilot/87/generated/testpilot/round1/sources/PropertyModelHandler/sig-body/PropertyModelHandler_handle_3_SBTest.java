package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class PropertyModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the Context that will receive the property
        Context mockContext = mock(Context.class);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(mockContext);

        // Mock a PropertyModel with a name and a value
        PropertyModel propertyModel = mock(PropertyModel.class);
        when(propertyModel.getName()).thenReturn("myProp");
        when(propertyModel.getValue()).thenReturn("myValue");

        // Create the handler under test
        PropertyModelHandler handler = new PropertyModelHandler();

        // Inject the mocked Context into the handler (the field is defined in the
        // superclass of PropertyModelHandler)
        Field ctxField = handler.getClass().getSuperclass().getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, mockContext);

        // Act ----------------------------------------------------------------
        handler.handle(mic, propertyModel);

        // Assert -------------------------------------------------------------
        // Verify that the property was stored in the Context
        verify(mockContext, times(1)).putProperty("myProp", "myValue");
        // No other interactions with the Context should have occurred
        verifyNoMoreInteractions(mockContext);
    }
}
