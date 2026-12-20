package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_STest {

    @Test
    public void testAttachRefencedAppenders() {
        // Arrange
        AppenderRefModelHandler handler = new AppenderRefModelHandler();

        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> appenderAttachable = mock(AppenderAttachable.class);
        @SuppressWarnings("unchecked")
        Appender<Appender<?>> appender = mock(Appender.class);

        // The name that the AppenderRefModel refers to
        String refName = "myAppender";

        // Stub the model to return the reference name
        when(appenderRefModel.getRef()).thenReturn(refName);
        // Stub the interpretation context to return the appender when asked for the reference
        when(mic.getObject(refName)).thenReturn(appender);

        // Act
        handler.attachRefencedAppenders(mic, appenderRefModel, appenderAttachable);

        // Assert
        // Verify that the appender was attached to the attachable
        verify(appenderAttachable, times(1)).addAppender(appender);
        // Verify that no error was reported to the ModelInterpretationContext
        verify(mic, never()).addError(anyString());
    }
}
