package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_STest {

    @Test
    public void testAttachRefencedAppenders() {
        // Arrange
        // Mock the ModelInterpretationContext – it is used only to retrieve objects by name (or id).
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);

        // Mock the AppenderRefModel – it supplies the reference (as a String) of the appender to attach.
        AppenderRefModel appenderRefModel = mock(AppenderRefModel.class);
        // The handler ultimately passes an int to mic.getObject, so we use a numeric string.
        int appenderId = 42;
        when(appenderRefModel.getRef()).thenReturn(String.valueOf(appenderId));

        // Mock the Appender that should be attached.
        @SuppressWarnings("unchecked")
        Appender<Object> appender = mock(Appender.class);
        // The context stores objects by id; when asked for the id we return the mock appender.
        when(mic.getObject(appenderId)).thenReturn(appender);

        // Mock the AppenderAttachable that will receive the appender.
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = mock(AppenderAttachable.class);

        // The handler under test requires a Context in its constructor.
        Context context = mock(Context.class);
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Act
        handler.attachRefencedAppenders(mic, appenderRefModel, attachable);

        // Assert
        // Verify that the attachable received exactly one call to addAppender with our mock appender.
        verify(attachable, times(1)).addAppender(appender);
        // No other interactions should have happened on the attachable.
        verifyNoMoreInteractions(attachable);
    }
}
