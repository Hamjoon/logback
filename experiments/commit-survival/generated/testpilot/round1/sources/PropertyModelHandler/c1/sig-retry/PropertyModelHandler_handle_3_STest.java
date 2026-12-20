package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PropertyModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange ------------------------------------------------------------
        // mock the interpretation context and its underlying Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context underlyingContext = mock(Context.class);
        when(mic.getContext()).thenReturn(underlyingContext);

        // create a PropertyModel with a CONTEXT scope
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("myKey");
        propertyModel.setValue("myValue");
        // In the version used by the tests the scope is set via a String
        propertyModel.setScope(ActionUtil.Scope.CONTEXT.name());

        // PropertyModelHandler needs a Context in its constructor
        Context handlerContext = mock(Context.class);
        PropertyModelHandler handler = new PropertyModelHandler(handlerContext);

        // Act ----------------------------------------------------------------
        handler.handle(mic, propertyModel);

        // Assert -------------------------------------------------------------
        // the property should be added to the underlying Context
        verify(underlyingContext, times(1)).putProperty("myKey", "myValue");
        // no error should have been reported on the interpretation context
        verify(mic, never()).addError(anyString());
    }
}
