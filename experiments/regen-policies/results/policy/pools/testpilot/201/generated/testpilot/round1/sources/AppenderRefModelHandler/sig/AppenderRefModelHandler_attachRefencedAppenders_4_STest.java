package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefModelHandler_attachRefencedAppenders_4_STest {

    @Test
    public void testAttachRefencedAppenders() {
        // Arrange
        final String APPENDER_NAME = "myAppender";

        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // Mock the AppenderRefModel to return the desired ref name
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        Mockito.when(appenderRefModel.getRef()).thenReturn(APPENDER_NAME);

        // Mock an Appender instance that should be attached
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) Mockito.mock(Appender.class);
        // The Context#getObject(Class, String) contract is used by the handler to locate the appender
        Mockito.when(context.getObject(Appender.class, APPENDER_NAME)).thenReturn(appender);

        // Mock the AppenderAttachable that will receive the appender
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = (AppenderAttachable<Object>) Mockito.mock(AppenderAttachable.class);

        // Create the handler under test
        AppenderRefModelHandler handler = new AppenderRefModelHandler();

        // Act
        handler.attachRefencedAppenders(mic, appenderRefModel, attachable);

        // Assert
        // Verify that the appender was attached exactly once
        Mockito.verify(attachable, Mockito.times(1)).addAppender(appender);

        // Verify that no error was reported to the ModelInterpretationContext
        Mockito.verify(mic, Mockito.never()).addError(Mockito.anyString());

        // Additionally, ensure that the handler does not attempt to add the same appender twice
        Mockito.verifyNoMoreInteractions(attachable);
    }
}
