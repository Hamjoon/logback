package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: mock the interpretation context and create a real PropertyModel
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("testKey");
        propertyModel.setValue("testValue");
        propertyModel.setScope(ActionUtil.Scope.LOCAL);

        // Create a mock Context required by the handler's constructor
        Context context = mock(Context.class);
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act: invoke the handle method
        handler.handle(mic, propertyModel);

        // Assert: the handler must add the property to the context as a substitution property
        verify(mic, times(1)).addSubstitutionProperty("testKey", "testValue");
        // No other interactions should have occurred
        verifyNoMoreInteractions(mic);
    }
}
