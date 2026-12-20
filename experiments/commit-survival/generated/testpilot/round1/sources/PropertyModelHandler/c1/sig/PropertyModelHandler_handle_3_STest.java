package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: create a mock ModelInterpretationContext and a PropertyModel with a CONTEXT scope
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("myKey");
        propertyModel.setValue("myValue");
        propertyModel.setScope(ActionUtil.Scope.CONTEXT); // the scope we want to test

        // Act: invoke the handler
        PropertyModelHandler handler = new PropertyModelHandler();
        handler.handle(mic, propertyModel);

        // Assert: the property should be added to the interpretation context
        verify(mic, times(1)).addProperty("myKey", "myValue");
        // No error should have been reported
        verify(mic, never()).addError(anyString());
    }
}
