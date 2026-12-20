package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;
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

        // Mock the InterpretationContext and its Context
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(ic.getContext()).thenReturn(context);

        // Mock the AppenderRefModel to return the desired ref name
        AppenderRefModel appenderRefModel = Mockito.mock(AppenderRefModel.class);
        Mockito.when(appenderRefModel.getRef()).thenReturn(APPENDER_NAME);

        // Mock an Appender instance that should be attached
        @SuppressWarnings("unchecked")
        Appender<Object> appender = (Appender<Object>) Mockito.mock(Appender.class);
        // The Context#getObject(String) contract is used by the handler to locate the appender
        Mockito.when(context.getObject(APPENDER_NAME)).thenReturn(appender);

        // Mock the AppenderAttachable that will receive the appender
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> attachable = (AppenderAttachable<Object>) Mockito.mock(AppenderAttachable.class);

        // Create the handler under test (it requires a Context in its constructor)
        AppenderRefModelHandler handler = new AppenderRefModelHandler(context);

        // Act
        handler.attachRefencedAppenders(ic, appenderRefModel, attachable);

        // Assert
        // Verify that the appender was attached exactly once
        Mockito.verify(attachable, Mockito.times(1)).addAppender(appender);

        // Verify that no error was reported to the InterpretationContext
        Mockito.verify(ic, Mockito.never()).addError(Mockito.anyString());

        // Ensure that the handler does not attempt to add the same appender twice
        Mockito.verifyNoMoreInteractions(attachable);
    }
}
