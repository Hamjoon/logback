package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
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

        // Define the stack behaviour of the interpretation context
        when(mic.peekObject()).thenReturn(appender);          // top of the stack = appender
        when(mic.peekObject(1)).thenReturn(parent);          // one level below = parent

        // Act
        AppenderModelHandler handler = new AppenderModelHandler();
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
