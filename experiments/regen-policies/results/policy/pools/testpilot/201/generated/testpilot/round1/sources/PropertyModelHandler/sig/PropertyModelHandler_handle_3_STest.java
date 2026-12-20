package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class PropertyModelHandler_handle_3_STest {

    @Test
    public void testHandle() {
        // Arrange: mock the interpretation context and the property model
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        PropertyModel propertyModel = mock(PropertyModel.class);

        // Define the property name, value and scope that the handler should process
        when(propertyModel.getName()).thenReturn("testKey");
        when(propertyModel.getValue()).thenReturn("testValue");
        when(propertyModel.getScope()).thenReturn(ActionUtil.Scope.LOCAL);

        // Create the handler under test
        PropertyModelHandler handler = new PropertyModelHandler();

        // Act: invoke the handle method
        handler.handle(mic, propertyModel);

        // Assert: the handler must add the property to the context as a substitution property
        verify(mic, times(1)).addSubstitutionProperty("testKey", "testValue");
        // No other interactions should have occurred
        verifyNoMoreInteractions(mic);
    }
}
