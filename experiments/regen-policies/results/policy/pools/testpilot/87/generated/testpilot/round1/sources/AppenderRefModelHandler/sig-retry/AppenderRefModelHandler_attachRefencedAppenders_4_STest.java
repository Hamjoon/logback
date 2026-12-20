package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_STest {

    @Test
    public void testAttachRefencedAppenders() {
        // Arrange
        // Mock the Logback Context required by the handler's constructor
        Context context = mock(Context.class);
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Mock the interpretation context used during processing
        InterpretationContext mic = mock(InterpretationContext.class);
        // Mock the model that holds the reference name
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        // Mock the attachable (e.g., Logger) that will receive the appender
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> appenderAttachable = mock(AppenderAttachable.class);
        // Mock the actual appender instance
        @SuppressWarnings("unchecked")
        Appender<Appender<?>> appender = mock(Appender.class);

        // The name that the AppenderRefModel refers to
        String refName = "myAppender";

        // Stub the model to return the reference name
        when(appenderRefModel.getRef()).thenReturn(refName);
        // Stub the interpretation context to return the appender when asked for the reference
        when(mic.getObject(refName)).thenReturn(appender);

        // Act
        // Note: the real method name in Logback is `attachReferencedAppenders`
        handler.attachReferencedAppenders(mic, appenderRefModel, appenderAttachable);

        // Assert
        // Verify that the appender was attached to the attachable exactly once
        verify(appenderAttachable, times(1)).addAppender(appender);
        // Verify that no error was reported to the InterpretationContext
        verify(mic, never()).addError(anyString());
    }
}
