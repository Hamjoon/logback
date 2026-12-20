package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderModelHandler_postHandle_3_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange
        String appenderName = "myAppender";

        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // Mock the AppenderModel to return a specific name
        AppenderModel appenderModel = mock(AppenderModel.class);
        when(appenderModel.getName()).thenReturn(appenderName);

        // Mock an Appender instance
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        when(appender.isStarted()).thenReturn(false);

        // Mock a parent that implements AppenderAttachable
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> parent = mock(AppenderAttachable.class);

        // Define the stack behaviour of the interpretation context:
        // first call to peekObject() returns the appender,
        // second call returns the parent (the code under test looks one level deeper).
        when(mic.peekObject()).thenReturn(appender, parent);

        // Mock a Context required by the handler's constructor
        Context context = mock(Context.class);

        // Act
        AppenderModelHandler handler = new AppenderModelHandler(context);
        handler.postHandle(mic, appenderModel);

        // Assert
        // The appender should have its name set
        verify(appender, times(1)).setName(appenderName);
        // Because it was not started, start() must be invoked
        verify(appender, times(1)).start();
        // The appender must be registered in the interpretation context
        verify(mic, times(1)).addObject(appenderName, appender);
        // The parent (if AppenderAttachable) must have the appender attached
        verify(parent, times(1)).addAppender(appender);
    }
}
